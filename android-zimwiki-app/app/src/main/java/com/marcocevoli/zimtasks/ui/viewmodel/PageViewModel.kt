package com.marcocevoli.zimtasks.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.marcocevoli.zimtasks.data.NotebookRepository
import com.marcocevoli.zimtasks.data.TaskParser
import com.marcocevoli.zimtasks.data.ZimBlock
import com.marcocevoli.zimtasks.data.ZimMarkupParser
import com.marcocevoli.zimtasks.model.PageContent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Backs a single page's view/edit screens: load, render into blocks, edit, save. */
class PageViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = NotebookRepository(application)

    private var fileUri: Uri? = null
    var pagePath: String = ""
        private set

    private val _content = MutableStateFlow(PageContent("", ""))
    val content: StateFlow<PageContent> = _content.asStateFlow()

    private val _blocks = MutableStateFlow<List<ZimBlock>>(emptyList())
    val blocks: StateFlow<List<ZimBlock>> = _blocks.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    fun load(uri: Uri, path: String) {
        fileUri = uri
        pagePath = path
        viewModelScope.launch {
            _loading.value = true
            val raw = repo.readText(uri).orEmpty()
            val parsed = repo.splitHeader(raw)
            _content.value = parsed
            _blocks.value = ZimMarkupParser.parse(parsed.body)
            _loading.value = false
        }
    }

    fun updateBody(newBody: String) {
        _content.value = _content.value.copy(body = newBody)
    }

    fun toggleCheckbox(lineIndex: Int) {
        val current = _content.value
        val newBody = TaskParser.toggleLine(current.body, lineIndex)
        _content.value = current.copy(body = newBody)
        _blocks.value = ZimMarkupParser.parse(newBody)
        save()
    }

    fun save() {
        val uri = fileUri ?: return
        val current = _content.value
        viewModelScope.launch {
            val header = current.header.ifEmpty { repo.newHeader() }
            repo.writeText(uri, header + current.body)
            _blocks.value = ZimMarkupParser.parse(current.body)
        }
    }
}
