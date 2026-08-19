package com.marcocevoli.zimtasks.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcocevoli.zimtasks.data.LINK_TAG
import com.marcocevoli.zimtasks.data.ZimBlock
import com.marcocevoli.zimtasks.model.TaskState
import com.marcocevoli.zimtasks.ui.viewmodel.NotebookViewModel
import com.marcocevoli.zimtasks.ui.viewmodel.PageViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageViewScreen(
    path: String,
    notebookViewModel: NotebookViewModel,
    onEdit: () -> Unit,
    onNavigateToPage: (String) -> Unit,
    onBack: () -> Unit
) {
    val pageViewModel: PageViewModel = viewModel()
    val node = notebookViewModel.findNode(path)

    LaunchedEffect(path, node?.fileUri) {
        val uri = node?.fileUri
        if (uri != null) pageViewModel.load(uri, path)
    }

    val blocks by pageViewModel.blocks.collectAsState()
    val loading by pageViewModel.loading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(path.substringAfterLast(":").ifEmpty { "Página" }) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editar")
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
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                items(blocks) { block ->
                    BlockView(
                        block = block,
                        onToggle = { lineIndex -> pageViewModel.toggleCheckbox(lineIndex) },
                        onLinkClick = { target -> onNavigateToPage(resolveLink(path, target)) }
                    )
                }
            }
        }
    }
}

private fun resolveLink(currentPath: String, target: String): String {
    if (target.startsWith(":")) return target.removePrefix(":")
    val parent = currentPath.substringBeforeLast(":", "")
    return if (parent.isEmpty()) target else "$parent:$target"
}

@Composable
private fun BlockView(
    block: ZimBlock,
    onToggle: (Int) -> Unit,
    onLinkClick: (String) -> Unit
) {
    when (block) {
        is ZimBlock.Heading -> {
            val style = when (block.level) {
                1 -> MaterialTheme.typography.headlineMedium
                2 -> MaterialTheme.typography.headlineSmall
                3 -> MaterialTheme.typography.titleLarge
                4 -> MaterialTheme.typography.titleMedium
                else -> MaterialTheme.typography.titleSmall
            }
            LinkableText(
                text = block.text,
                style = style.copy(fontWeight = FontWeight.Bold),
                onLinkClick = onLinkClick,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        is ZimBlock.Paragraph -> LinkableText(
            text = block.text,
            style = MaterialTheme.typography.bodyLarge,
            onLinkClick = onLinkClick,
            modifier = Modifier.padding(vertical = 2.dp)
        )
        is ZimBlock.Bullet -> Row(modifier = Modifier.padding(start = (block.indent * 16).dp, top = 2.dp, bottom = 2.dp)) {
            Text("•  ")
            LinkableText(block.text, MaterialTheme.typography.bodyLarge, onLinkClick, Modifier)
        }
        is ZimBlock.Checkbox -> Row(
            modifier = Modifier
                .padding(start = (block.indent * 16).dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = block.state == TaskState.DONE,
                onCheckedChange = { onToggle(block.lineIndex) }
            )
            val textStyle = if (block.state == TaskState.DONE || block.state == TaskState.CANCELLED) {
                MaterialTheme.typography.bodyLarge.copy(textDecoration = TextDecoration.LineThrough)
            } else {
                MaterialTheme.typography.bodyLarge
            }
            LinkableText(block.text, textStyle, onLinkClick, Modifier)
        }
        is ZimBlock.Code -> Text(
            text = block.text,
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        )
        ZimBlock.Blank -> Spacer(modifier = Modifier.padding(4.dp))
    }
}

@Composable
private fun LinkableText(
    text: AnnotatedString,
    style: TextStyle,
    onLinkClick: (String) -> Unit,
    modifier: Modifier
) {
    ClickableText(
        text = text,
        style = style.copy(color = MaterialTheme.colorScheme.onSurface),
        modifier = modifier,
        onClick = { offset ->
            text.getStringAnnotations(tag = LINK_TAG, start = offset, end = offset).firstOrNull()?.let {
                onLinkClick(it.item)
            }
        }
    )
}
