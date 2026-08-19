package com.marcocevoli.zimtasks.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "zimtasks_prefs")
private val NOTEBOOK_URI_KEY = stringPreferencesKey("notebook_tree_uri")

/** Remembers which SAF tree Uri the user picked as their Zim notebook folder. */
class PreferencesRepository(private val context: Context) {

    val notebookUri: Flow<String?> = context.dataStore.data.map { it[NOTEBOOK_URI_KEY] }

    suspend fun setNotebookUri(uri: String) {
        context.dataStore.edit { it[NOTEBOOK_URI_KEY] = uri }
    }

    suspend fun clearNotebookUri() {
        context.dataStore.edit { it.remove(NOTEBOOK_URI_KEY) }
    }
}
