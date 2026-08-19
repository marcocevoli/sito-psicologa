package com.marcocevoli.zimtasks.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.marcocevoli.zimtasks.ui.screens.NotebookPickerScreen
import com.marcocevoli.zimtasks.ui.screens.PageEditScreen
import com.marcocevoli.zimtasks.ui.screens.PageTreeScreen
import com.marcocevoli.zimtasks.ui.screens.PageViewScreen
import com.marcocevoli.zimtasks.ui.screens.TasksScreen
import com.marcocevoli.zimtasks.ui.viewmodel.NotebookViewModel
import java.net.URLDecoder
import java.net.URLEncoder

fun encodePath(path: String): String = URLEncoder.encode(path, "UTF-8")
fun decodePath(encoded: String): String = URLDecoder.decode(encoded, "UTF-8")

object Routes {
    const val PICKER = "picker"
    const val TREE = "tree/{path}"
    const val VIEW = "view/{path}"
    const val EDIT = "edit/{path}"
    const val TASKS = "tasks"

    fun tree(path: String) = "tree/${encodePath(path)}"
    fun view(path: String) = "view/${encodePath(path)}"
    fun edit(path: String) = "edit/${encodePath(path)}"
}

@Composable
fun ZimNavGraph(notebookViewModel: NotebookViewModel) {
    val navController: NavHostController = rememberNavController()
    val notebookUri by notebookViewModel.notebookUri.collectAsState()

    NavHost(
        navController = navController,
        startDestination = if (notebookUri != null) Routes.tree("") else Routes.PICKER
    ) {
        composable(Routes.PICKER) {
            NotebookPickerScreen(
                onNotebookSelected = { uri ->
                    notebookViewModel.selectNotebook(uri)
                    navController.navigate(Routes.tree("")) {
                        popUpTo(Routes.PICKER) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = Routes.TREE,
            arguments = listOf(navArgument("path") { type = NavType.StringType })
        ) { backStackEntry ->
            val path = decodePath(backStackEntry.arguments?.getString("path") ?: "")
            PageTreeScreen(
                path = path,
                notebookViewModel = notebookViewModel,
                onOpenPage = { p -> navController.navigate(Routes.view(p)) },
                onOpenFolder = { p -> navController.navigate(Routes.tree(p)) },
                onOpenTasks = { navController.navigate(Routes.TASKS) },
                onChangeNotebook = {
                    notebookViewModel.changeNotebook()
                    navController.navigate(Routes.PICKER) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = if (path.isNotEmpty()) ({ navController.popBackStack() }) else null
            )
        }
        composable(
            route = Routes.VIEW,
            arguments = listOf(navArgument("path") { type = NavType.StringType })
        ) { backStackEntry ->
            val path = decodePath(backStackEntry.arguments?.getString("path") ?: "")
            PageViewScreen(
                path = path,
                notebookViewModel = notebookViewModel,
                onEdit = { navController.navigate(Routes.edit(path)) },
                onNavigateToPage = { p -> navController.navigate(Routes.view(p)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument("path") { type = NavType.StringType })
        ) { backStackEntry ->
            val path = decodePath(backStackEntry.arguments?.getString("path") ?: "")
            PageEditScreen(
                path = path,
                notebookViewModel = notebookViewModel,
                onDone = { navController.popBackStack() }
            )
        }
        composable(Routes.TASKS) {
            TasksScreen(
                notebookViewModel = notebookViewModel,
                onOpenPage = { p -> navController.navigate(Routes.view(p)) },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
