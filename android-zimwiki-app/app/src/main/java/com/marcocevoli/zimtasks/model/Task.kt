package com.marcocevoli.zimtasks.model

import java.time.LocalDate

/**
 * Mirrors the checkbox states used by Zim's "Tasks" (tasklist) plugin:
 * [ ] open, [*] done, [x] cancelled/rejected, [>] migrated, [<] transmigrated.
 */
enum class TaskState(val marker: Char) {
    OPEN(' '),
    DONE('*'),
    CANCELLED('x'),
    MIGRATED('>'),
    TRANSMIGRATED('<');

    companion object {
        fun fromMarker(c: Char): TaskState = when (c.lowercaseChar()) {
            ' ' -> OPEN
            '*' -> DONE
            'x' -> CANCELLED
            '>' -> MIGRATED
            '<' -> TRANSMIGRATED
            else -> OPEN
        }
    }
}

data class ZimTask(
    val pagePath: String,
    val pageTitle: String,
    val lineIndex: Int,
    val rawLine: String,
    val state: TaskState,
    val text: String,
    val priority: Int,
    val dueDate: LocalDate?,
    val tags: List<String>
)
