package com.marcocevoli.zimtasks.data

import com.marcocevoli.zimtasks.model.TaskState
import com.marcocevoli.zimtasks.model.ZimTask
import java.time.LocalDate

/**
 * Extracts and edits checkbox lines the way Zim's "Tasks" (tasklist) plugin does:
 * a line is a task when it looks like `[ ] some text`, optionally indented with
 * tabs, and it may carry `@tag`, `!`/`!!`/`!!!` priority and `<yyyy-mm-dd>` due
 * date markers anywhere in the text.
 */
object TaskParser {

    private val checkboxRegex = Regex("^([\\t ]*)\\[([ xX*<>])]\\s?(.*)$")
    private val dueDateRegex = Regex("<(\\d{4}-\\d{2}-\\d{2})>")
    private val tagRegex = Regex("@([\\w-]+)")
    private val priorityRegex = Regex("(?:^|\\s)(!{1,3})(?:\\s|$)")

    fun parsePage(pagePath: String, pageTitle: String, body: String): List<ZimTask> {
        val tasks = mutableListOf<ZimTask>()
        val lines = body.split("\n")
        for ((index, line) in lines.withIndex()) {
            val m = checkboxRegex.matchEntire(line) ?: continue
            val state = TaskState.fromMarker(m.groupValues[2][0])
            val rest = m.groupValues[3]

            val due = dueDateRegex.find(rest)?.groupValues?.get(1)?.let {
                runCatching { LocalDate.parse(it) }.getOrNull()
            }
            val tags = tagRegex.findAll(rest).map { it.groupValues[1] }.toList()
            val priority = priorityRegex.find(rest)?.groupValues?.get(1)?.length ?: 0

            val cleanText = rest
                .replace(dueDateRegex, "")
                .replace(tagRegex, "")
                .replace(priorityRegex, " ")
                .trim()

            tasks.add(
                ZimTask(
                    pagePath = pagePath,
                    pageTitle = pageTitle,
                    lineIndex = index,
                    rawLine = line,
                    state = state,
                    text = cleanText,
                    priority = priority,
                    dueDate = due,
                    tags = tags
                )
            )
        }
        return tasks
    }

    /** Toggles a checkbox line between open and done, returning the updated full body. */
    fun toggleLine(body: String, lineIndex: Int): String {
        val lines = body.split("\n").toMutableList()
        if (lineIndex !in lines.indices) return body
        val line = lines[lineIndex]
        val m = checkboxRegex.matchEntire(line) ?: return body
        val current = TaskState.fromMarker(m.groupValues[2][0])
        val newMarker = if (current == TaskState.OPEN) TaskState.DONE.marker else TaskState.OPEN.marker
        val bracket = line.indexOf('[')
        lines[lineIndex] = line.replaceRange(bracket + 1, bracket + 2, newMarker.toString())
        return lines.joinToString("\n")
    }

    fun setLineState(body: String, lineIndex: Int, state: TaskState): String {
        val lines = body.split("\n").toMutableList()
        if (lineIndex !in lines.indices) return body
        val line = lines[lineIndex]
        if (!checkboxRegex.matches(line)) return body
        val bracket = line.indexOf('[')
        lines[lineIndex] = line.replaceRange(bracket + 1, bracket + 2, state.marker.toString())
        return lines.joinToString("\n")
    }
}
