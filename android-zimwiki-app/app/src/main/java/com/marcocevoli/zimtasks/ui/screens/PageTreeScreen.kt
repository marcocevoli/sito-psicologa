package com.marcocevoli.zimtasks.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marcocevoli.zimtasks.model.PageNode
import com.marcocevoli.zimtasks.ui.viewmodel.NotebookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageTreeScreen(
    path: String,
    notebookViewModel: NotebookViewModel,
    onOpenPage: (String) -> Unit,
    onOpenFolder: (String) -> Unit,
    onOpenTasks: () -> Unit,
    onChangeNotebook: () -> Unit,
    onBack: (() -> Unit)?
) {
    val tree by notebookViewModel.tree.collectAsState()
    val loading by notebookViewModel.loading.collectAsState()
    val node = if (path.isEmpty()) null else notebookViewModel.findNode(path)
    val children = node?.children ?: tree

    var showNewPageDialog by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (path.isEmpty()) "Notebook" else path.substringAfterLast(":")) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Atrás")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onOpenTasks) {
                        Icon(Icons.Filled.Checklist, contentDescription = "Tareas")
                    }
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Más")
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Cambiar notebook") },
                            onClick = { menuExpanded = false; onChangeNotebook() }
                        )
                        DropdownMenuItem(
                            text = { Text("Actualizar") },
                            onClick = { menuExpanded = false; notebookViewModel.refresh() }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showNewPageDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Nueva página")
            }
        }
    ) { padding ->
        if (children.isEmpty() && !loading) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text("No hay páginas todavía. Usa + para crear la primera.")
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(children, key = { it.path }) { child ->
                    PageRow(
                        node = child,
                        onOpenPage = { onOpenPage(child.path) },
                        onOpenFolder = { onOpenFolder(child.path) }
                    )
                }
            }
        }
    }

    if (showNewPageDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewPageDialog = false },
            title = { Text("Nueva página") },
            text = {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Título") })
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        notebookViewModel.createPage(path, name) { newPath -> onOpenPage(newPath) }
                    }
                    showNewPageDialog = false
                }) { Text("Crear") }
            },
            dismissButton = {
                TextButton(onClick = { showNewPageDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun PageRow(node: PageNode, onOpenPage: () -> Unit, onOpenFolder: () -> Unit) {
    ListItem(
        headlineContent = { Text(node.name) },
        leadingContent = {
            Icon(
                imageVector = if (node.hasContent) Icons.Filled.Description else Icons.Filled.Folder,
                contentDescription = null
            )
        },
        trailingContent = {
            if (node.children.isNotEmpty()) {
                IconButton(onClick = onOpenFolder) {
                    Icon(Icons.Filled.Folder, contentDescription = "Ver subpáginas")
                }
            }
        },
        modifier = Modifier.fillMaxWidth().clickable {
            if (node.hasContent) onOpenPage() else onOpenFolder()
        }
    )
}
