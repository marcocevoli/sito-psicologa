package com.marcocevoli.zimtasks.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.marcocevoli.zimtasks.model.TaskState

/** Tag used on [AnnotatedString] link spans; read it back with getStringAnnotations. */
const val LINK_TAG = "zim_link"

sealed class ZimBlock {
    data class Heading(val level: Int, val text: AnnotatedString) : ZimBlock()
    data class Paragraph(val text: AnnotatedString) : ZimBlock()
    data class Bullet(val indent: Int, val text: AnnotatedString) : ZimBlock()
    data class Checkbox(val indent: Int, val state: TaskState, val text: AnnotatedString, val lineIndex: Int) : ZimBlock()
    data class Code(val text: String) : ZimBlock()
    data object Blank : ZimBlock()
}

/**
 * A small, line-based renderer for the subset of Zim wiki markup a personal
 * notebook actually uses: headings, bold/italic/verbatim/strikethrough, bullet
 * lists, checkboxes (the Tasks plugin), links and ''' verbatim ''' blocks.
 */
object ZimMarkupParser {

    private val headingRegex = Regex("^(=+)\\s*(.*?)\\s*=+$")
    private val checkboxRegex = Regex("^([\\t ]*)\\[([ xX*<>])]\\s?(.*)$")
    private val bulletRegex = Regex("^([\\t ]*)[*•]\\s+(.*)$")

    fun parse(body: String): List<ZimBlock> {
        val lines = body.split("\n")
        val blocks = mutableListOf<ZimBlock>()
        var inCodeBlock = false
        val codeBuffer = StringBuilder()

        fun flushCode() {
            if (codeBuffer.isNotEmpty()) {
                blocks.add(ZimBlock.Code(codeBuffer.toString().trimEnd('\n')))
                codeBuffer.clear()
            }
        }

        for ((index, line) in lines.withIndex()) {
            if (line.trim() == "'''") {
                if (inCodeBlock) {
                    flushCode()
                    inCodeBlock = false
                } else {
                    inCodeBlock = true
                }
                continue
            }
            if (inCodeBlock) {
                codeBuffer.append(line).append("\n")
                continue
            }

            if (line.isBlank()) {
                blocks.add(ZimBlock.Blank)
                continue
            }

            val heading = headingRegex.matchEntire(line.trim())
            if (heading != null) {
                val eqCount = heading.groupValues[1].length
                val level = (7 - eqCount).coerceIn(1, 5)
                blocks.add(ZimBlock.Heading(level, parseInline(heading.groupValues[2])))
                continue
            }

            val checkbox = checkboxRegex.matchEntire(line)
            if (checkbox != null) {
                val indent = tabIndent(checkbox.groupValues[1])
                val state = TaskState.fromMarker(checkbox.groupValues[2][0])
                blocks.add(ZimBlock.Checkbox(indent, state, parseInline(checkbox.groupValues[3]), index))
                continue
            }

            val bullet = bulletRegex.matchEntire(line)
            if (bullet != null) {
                val indent = tabIndent(bullet.groupValues[1])
                blocks.add(ZimBlock.Bullet(indent, parseInline(bullet.groupValues[2])))
                continue
            }

            blocks.add(ZimBlock.Paragraph(parseInline(line)))
        }
        flushCode()
        return blocks
    }

    private fun tabIndent(whitespace: String): Int =
        whitespace.count { it == '\t' } + whitespace.count { it == ' ' } / 4

    fun parseInline(raw: String): AnnotatedString = buildAnnotatedString {
        var i = 0
        val n = raw.length
        while (i < n) {
            when {
                raw.startsWith("[[", i) -> {
                    val end = raw.indexOf("]]", i + 2)
                    if (end == -1) {
                        append(raw[i]); i++
                    } else {
                        val inner = raw.substring(i + 2, end)
                        val parts = inner.split("|", limit = 2)
                        val target = parts[0].trim()
                        val label = if (parts.size > 1) parts[1].trim() else target
                        pushStringAnnotation(tag = LINK_TAG, annotation = target)
                        withStyle(SpanStyle(color = Color(0xFF2E7D6B), textDecoration = TextDecoration.Underline)) {
                            append(label)
                        }
                        pop()
                        i = end + 2
                    }
                }
                raw.startsWith("**", i) -> {
                    val end = raw.indexOf("**", i + 2)
                    if (end == -1) {
                        append(raw[i]); i++
                    } else {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(raw.substring(i + 2, end)) }
                        i = end + 2
                    }
                }
                raw.startsWith("//", i) -> {
                    val end = raw.indexOf("//", i + 2)
                    if (end == -1) {
                        append(raw[i]); i++
                    } else {
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(raw.substring(i + 2, end)) }
                        i = end + 2
                    }
                }
                raw.startsWith("~~", i) -> {
                    val end = raw.indexOf("~~", i + 2)
                    if (end == -1) {
                        append(raw[i]); i++
                    } else {
                        withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) { append(raw.substring(i + 2, end)) }
                        i = end + 2
                    }
                }
                raw.startsWith("''", i) -> {
                    val end = raw.indexOf("''", i + 2)
                    if (end == -1) {
                        append(raw[i]); i++
                    } else {
                        withStyle(SpanStyle(fontFamily = FontFamily.Monospace)) { append(raw.substring(i + 2, end)) }
                        i = end + 2
                    }
                }
                else -> {
                    append(raw[i]); i++
                }
            }
        }
    }
}
