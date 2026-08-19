package com.marcocevoli.zimtasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marcocevoli.zimtasks.ui.nav.ZimNavGraph
import com.marcocevoli.zimtasks.ui.theme.ZimTasksTheme
import com.marcocevoli.zimtasks.ui.viewmodel.NotebookViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZimTasksTheme {
                val notebookViewModel: NotebookViewModel = viewModel()
                ZimNavGraph(notebookViewModel = notebookViewModel)
            }
        }
    }
}
