package com.marcocevoli.zimtasks.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marcocevoli.zimtasks.model.TaskState
import com.marcocevoli.zimtasks.model.ZimTask
import com.marcocevoli.zimtasks.ui.viewmodel.NotebookViewModel
import com.marcocevoli.zimtasks.ui.viewmodel.TasksViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    notebookViewModel: NotebookViewModel,
    onOpenPage: (String) -> Unit,
    onBack: () -> Unit
) {
    val tasksViewModel: TasksViewModel = viewModel()
    val root = notebookViewModel.root

    LaunchedEffect(root) {
        if (root != null) tasksViewModel.scan(root)
    }

    val tasks by tasksViewModel.tasks.collectAsState()
    val loading by tasksViewModel.loading.collectAsState()
    val openTasks = tasks.filter { it.state == TaskState.OPEN }
        .sortedWith(compareByDescending<ZimTask> { it.priority }.thenBy { it.dueDate?.toString() ?: "9999-99-99" })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tareas pendientes (${openTasks.size})") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { padding ->
        if (loading) {
            Row(
                modifier = Modifier.fillMaxSize().padding(padding),
                horizontalArrangement = Arrangement.Center
            ) { CircularProgressIndicator() }
        } else if (openTasks.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
                Text("No hay tareas pendientes. ¡Todo al día!")
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(openTasks, key = { "${it.pagePath}#${it.lineIndex}" }) { task ->
                    TaskRow(
                        task = task,
                        onToggle = { if (root != null) tasksViewModel.toggle(root, task) },
                        onOpenPage = { onOpenPage(task.pagePath) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskRow(task: ZimTask, onToggle: () -> Unit, onOpenPage: () -> Unit) {
    ListItem(
        headlineContent = { Text(task.text) },
        supportingContent = {
            val meta = buildString {
                append(task.pageTitle)
                if (task.dueDate != null) append("  ·  vence ${task.dueDate}")
                if (task.tags.isNotEmpty()) append("  ·  ${task.tags.joinToString(" ") { "@$it" }}")
            }
            Text(meta, style = MaterialTheme.typography.bodySmall)
        },
        leadingContent = {
            Checkbox(checked = false, onCheckedChange = { onToggle() })
        },
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenPage)
    )
}
