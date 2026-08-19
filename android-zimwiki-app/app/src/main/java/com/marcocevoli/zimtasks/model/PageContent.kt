package com.marcocevoli.zimtasks.model

/**
 * A parsed Zim page file: the Zim header ("Content-Type: ...", ending in a blank
 * line) kept verbatim, and the wiki-markup body that the editor/renderer works on.
 */
data class PageContent(
    val header: String,
    val body: String
)
