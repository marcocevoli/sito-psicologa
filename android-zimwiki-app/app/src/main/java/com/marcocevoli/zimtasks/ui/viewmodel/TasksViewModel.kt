package com.marcocevoli.zimtasks.ui.viewmodel

import android.app.Application
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.marcocevoli.zimtasks.data.NotebookRepository
import com.marcocevoli.zimtasks.data.TaskParser
import com.marcocevoli.zimtasks.model.ZimTask
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Scans every page in the notebook and aggregates their Tasks-plugin checkboxes. */
class TasksViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = NotebookRepository(application)

    private val _tasks = MutableStateFlow<List<ZimTask>>(emptyList())
    val tasks: StateFlow<List<ZimTask>> = _tasks.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    fun scan(root: DocumentFile) {
        viewModelScope.launch {
            _loading.value = true
            val pages = repo.readAllPages(root)
            val all = mutableListOf<ZimTask>()
            for ((path, raw) in pages) {
                val body = repo.splitHeader(raw).body
                val title = path.substringAfterLast(":")
                all.addAll(TaskParser.parsePage(path, title, body))
            }
            _tasks.value = all
            _loading.value = false
        }
    }

    fun toggle(root: DocumentFile, task: ZimTask) {
        viewModelScope.launch {
            val file = repo.findPageFile(root, task.pagePath) ?: return@launch
            val raw = repo.readText(file.uri) ?: return@launch
            val parsed = repo.splitHeader(raw)
            val newBody = TaskParser.toggleLine(parsed.body, task.lineIndex)
            repo.writeText(file.uri, parsed.header.ifEmpty { repo.newHeader() } + newBody)
            scan(root)
        }
    }
}
