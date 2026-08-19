package com.marcocevoli.zimtasks.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marcocevoli.zimtasks.ui.viewmodel.NotebookViewModel
import com.marcocevoli.zimtasks.ui.viewmodel.PageViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageEditScreen(
    path: String,
    notebookViewModel: NotebookViewModel,
    onDone: () -> Unit
) {
    val pageViewModel: PageViewModel = viewModel()
    val node = notebookViewModel.findNode(path)

    LaunchedEffect(path, node?.fileUri) {
        val uri = node?.fileUri
        if (uri != null) pageViewModel.load(uri, path)
    }

    val content by pageViewModel.content.collectAsState()
    var fieldValue by remember(content.body) { mutableStateOf(TextFieldValue(content.body)) }

    fun wrapSelection(prefix: String, suffix: String) {
        val selection = fieldValue.selection
        val text = fieldValue.text
        val newText = text.substring(0, selection.start) + prefix +
            text.substring(selection.start, selection.end) + suffix +
            text.substring(selection.end)
        val newCursor = selection.end + prefix.length + suffix.length
        fieldValue = TextFieldValue(newText, TextRange(newCursor))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar: ${path.substringAfterLast(":")}") },
                navigationIcon = {
                    IconButton(onClick = {
                        pageViewModel.updateBody(fieldValue.text)
                        pageViewModel.save()
                        onDone()
                    }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Guardar y volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                TextButton(onClick = { wrapSelection("**", "**") }) { Text("B") }
                TextButton(onClick = { wrapSelection("//", "//") }) { Text("I") }
                TextButton(onClick = { wrapSelection("[ ] ", "") }) { Text("☐") }
                TextButton(onClick = { wrapSelection("====== ", " ======") }) { Text("H") }
            }
            OutlinedTextField(
                value = fieldValue,
                onValueChange = { fieldValue = it },
                modifier = Modifier.fillMaxSize().padding(8.dp),
                textStyle = TextStyle(fontFamily = FontFamily.Monospace)
            )
        }
    }
}
