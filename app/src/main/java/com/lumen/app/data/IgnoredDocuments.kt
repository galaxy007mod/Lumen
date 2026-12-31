package com.lumen.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Documents the user told the library to stop waiting for ("Ignore" on a pending
 * file). The index worker skips them — and abandons one it is in the middle of —
 * so a huge or stuck PDF can no longer hold up the rest of its folder pass, and
 * the folder pass reaches its end-of-run clean-up of files that no longer exist.
 *
 * Stored as a set of document URIs in SharedPreferences; the in-memory flow lets
 * the Library UI and the worker see changes immediately.
 */
object IgnoredDocuments {
    private const val PREFS = "lumen_ignored_documents"
    private const val KEY_URIS = "uris"

    private val _uris = MutableStateFlow<Set<String>>(emptySet())
    val uris: StateFlow<Set<String>> = _uris.asStateFlow()

    @Volatile
    private var loaded = false

    fun load(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            _uris.value = prefs(context).getStringSet(KEY_URIS, emptySet()).orEmpty().toSet()
            loaded = true
        }
    }

    fun contains(uri: String): Boolean = uri in _uris.value

    fun ignore(context: Context, uri: String) {
        load(context)
        update(context) { it + uri }
    }

    fun unignore(context: Context, uri: String) {
        load(context)
        update(context) { it - uri }
    }

    private fun update(context: Context, change: (Set<String>) -> Set<String>) {
        val next = change(_uris.value)
        _uris.value = next
        prefs(context).edit().putStringSet(KEY_URIS, HashSet(next)).apply()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
