package com.marcocevoli.zimtasks.data

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.marcocevoli.zimtasks.model.PageContent
import com.marcocevoli.zimtasks.model.PageNode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

private const val DEFAULT_HEADER_FORMAT =
    "Content-Type: text/x-zim-wiki\nWiki-Format: zim 0.6\nCreation-Date: %s\n\n"

/** Reads and writes a Zim notebook stored under a Storage Access Framework tree Uri. */
class NotebookRepository(private val context: Context) {

    fun openRoot(treeUri: Uri): DocumentFile? =
        DocumentFile.fromTreeUri(context, treeUri)

    /** Recursively builds the page tree starting at [root]. */
    suspend fun buildTree(root: DocumentFile): List<PageNode> = withContext(Dispatchers.IO) {
        buildChildren(root, "")
    }

    private fun buildChildren(folder: DocumentFile, parentPath: String): List<PageNode> {
        val entries = folder.listFiles()
        val fileByName = HashMap<String, DocumentFile>()
        val dirByName = HashMap<String, DocumentFile>()
        val names = LinkedHashSet<String>()

        for (child in entries) {
            val name = child.name ?: continue
            if (name.startsWith(".")) continue
            if (child.isDirectory) {
                dirByName[name] = child
                names.add(name)
            } else if (child.isFile && name.endsWith(".txt")) {
                val base = name.removeSuffix(".txt")
                fileByName[base] = child
                names.add(base)
            }
        }

        return names.sorted().map { base ->
            val path = if (parentPath.isEmpty()) base else "$parentPath:$base"
            val fileDoc = fileByName[base]
            val dirDoc = dirByName[base]
            PageNode(
                name = base,
                path = path,
                fileUri = fileDoc?.uri,
                folderUri = dirDoc?.uri,
                hasContent = fileDoc != null,
                children = if (dirDoc != null) buildChildren(dirDoc, path) else emptyList()
            )
        }
    }

    /** Reads every page file under [root]. Used by the notebook-wide task scan. */
    suspend fun readAllPages(root: DocumentFile): List<Pair<String, String>> = withContext(Dispatchers.IO) {
        val out = mutableListOf<Pair<String, String>>()
        collectPages(root, "", out)
        out
    }

    private fun collectPages(folder: DocumentFile, parentPath: String, out: MutableList<Pair<String, String>>) {
        for (child in folder.listFiles()) {
            val name = child.name ?: continue
            if (name.startsWith(".")) continue
            if (child.isDirectory) {
                val path = if (parentPath.isEmpty()) name else "$parentPath:$name"
                collectPages(child, path, out)
            } else if (child.isFile && name.endsWith(".txt")) {
                val base = name.removeSuffix(".txt")
                val path = if (parentPath.isEmpty()) base else "$parentPath:$base"
                readTextBlocking(child.uri)?.let { out.add(path to it) }
            }
        }
    }

    suspend fun readText(uri: Uri): String? = withContext(Dispatchers.IO) { readTextBlocking(uri) }

    private fun readTextBlocking(uri: Uri): String? = runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
        }
    }.getOrNull()

    suspend fun writeText(uri: Uri, text: String) = withContext(Dispatchers.IO) {
        context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
            out.write(text.toByteArray(Charsets.UTF_8))
        }
    }

    fun splitHeader(raw: String): PageContent {
        val marker = "\n\n"
        val idx = raw.indexOf(marker)
        return if (raw.startsWith("Content-Type:") && idx != -1) {
            PageContent(header = raw.substring(0, idx + marker.length), body = raw.substring(idx + marker.length))
        } else {
            PageContent(header = "", body = raw)
        }
    }

    fun newHeader(): String {
        val now = OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        return DEFAULT_HEADER_FORMAT.format(now)
    }

    /**
     * Creates a new page at colon-separated [path] (e.g. "Projects:Website") under
     * [root], creating any missing parent folders. Returns the new file's Uri.
     */
    suspend fun createPage(root: DocumentFile, path: String, title: String): Uri? = withContext(Dispatchers.IO) {
        val segments = path.split(":").filter { it.isNotBlank() }
        if (segments.isEmpty()) return@withContext null

        var folder = root
        for (i in 0 until segments.size - 1) {
            val seg = segments[i]
            folder = folder.findFile(seg)?.takeIf { it.isDirectory }
                ?: folder.createDirectory(seg)
                ?: return@withContext null
        }

        val fileName = "${segments.last()}.txt"
        val existing = folder.findFile(fileName)
        val file = existing ?: folder.createFile("text/plain", fileName) ?: return@withContext null
        if (existing == null) {
            writeText(file.uri, newHeader() + "====== $title ======\n\n")
        }
        file.uri
    }

    /** Finds the DocumentFile for an existing page, given its colon-separated path. */
    suspend fun findPageFile(root: DocumentFile, path: String): DocumentFile? = withContext(Dispatchers.IO) {
        val segments = path.split(":").filter { it.isNotBlank() }
        if (segments.isEmpty()) return@withContext null

        var folder = root
        for (i in 0 until segments.size - 1) {
            folder = folder.findFile(segments[i])?.takeIf { it.isDirectory } ?: return@withContext null
        }
        folder.findFile("${segments.last()}.txt")
    }
}
