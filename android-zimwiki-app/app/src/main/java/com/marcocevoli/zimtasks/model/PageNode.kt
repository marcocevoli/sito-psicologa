package com.marcocevoli.zimtasks.model

import android.net.Uri

/**
 * A single entry in the Zim notebook page tree.
 *
 * Zim maps page "Foo:Bar" to file `Foo/Bar.txt`. A node can have page content
 * (a `.txt` file), child pages (a folder of the same name), both, or neither
 * (a folder that only exists to hold children).
 */
data class PageNode(
    val name: String,
    val path: String,
    val fileUri: Uri?,
    val folderUri: Uri?,
    val hasContent: Boolean,
    val children: List<PageNode>
)
