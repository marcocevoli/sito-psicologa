package com.marcocevoli.zimtasks.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.marcocevoli.zimtasks.data.NotebookRepository
import com.marcocevoli.zimtasks.data.PreferencesRepository
import com.marcocevoli.zimtasks.model.PageNode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NotebookViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = NotebookRepository(application)
    private val prefs = PreferencesRepository(application)

    private val _notebookUri = MutableStateFlow<Uri?>(null)
    val notebookUri: StateFlow<Uri?> = _notebookUri.asStateFlow()

    private val _tree = MutableStateFlow<List<PageNode>>(emptyList())
    val tree: StateFlow<List<PageNode>> = _tree.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    var root: DocumentFile? = null
        private set

    init {
        viewModelScope.launch {
            prefs.notebookUri.collect { stored ->
                if (stored != null) {
                    val uri = Uri.parse(stored)
                    _notebookUri.value = uri
                    loadTree(uri)
                }
            }
        }
    }

    fun selectNotebook(uri: Uri) {
        viewModelScope.launch { prefs.setNotebookUri(uri.toString()) }
    }

    private suspend fun loadTree(uri: Uri) {
        _loading.value = true
        val rootDoc = repo.openRoot(uri)
        root = rootDoc
        _tree.value = if (rootDoc != null) repo.buildTree(rootDoc) else emptyList()
        _loading.value = false
    }

    fun refresh() {
        val uri = _notebookUri.value ?: return
        viewModelScope.launch { loadTree(uri) }
    }

    fun changeNotebook() {
        viewModelScope.launch {
            prefs.clearNotebookUri()
            _notebookUri.value = null
            _tree.value = emptyList()
            root = null
        }
    }

    fun findNode(path: String, nodes: List<PageNode> = tree.value): PageNode? {
        for (node in nodes) {
            if (node.path == path) return node
            findNode(path, node.children)?.let { return it }
        }
        return null
    }

    fun createPage(parentPath: String, title: String, onCreated: (String) -> Unit) {
        val rootDoc = root ?: return
        val safeName = title.trim().replace(":", "")
        if (safeName.isBlank()) return
        val path = if (parentPath.isEmpty()) safeName else "$parentPath:$safeName"

        viewModelScope.launch {
            val uri = repo.createPage(rootDoc, path, safeName)
            if (uri != null) {
                loadTree(_notebookUri.value ?: return@launch)
                onCreated(path)
            }
        }
    }
}
