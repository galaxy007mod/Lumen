package com.lumen.app.ui.search

import com.lumen.app.domain.model.SearchResult

/**
 * The PDFs of the search the reader is currently working through, in result
 * order, so the viewer can step to the previous/next PDF without going back.
 * In-memory only: it describes the last search the user opened a result from.
 */
object SearchResultSession {
    data class Doc(
        val uri: String,
        val filename: String,
        val page: Int,
        val keyword: String,
        val occurrence: Int,
    )

    @Volatile
    var docs: List<Doc> = emptyList()
        private set

    /** One entry per document (its best-ranked result), in result order. */
    fun set(results: List<SearchResult>, query: String) {
        val seen = HashSet<String>()
        docs = results.mapNotNull { r ->
            if (!seen.add(r.uri)) return@mapNotNull null
            val inText = !r.isFilenameMatch && !r.isNoteMatch
            Doc(
                uri = r.uri,
                filename = r.filename,
                page = r.pageNumber,
                keyword = if (inText) query else "",
                occurrence = if (inText) r.occurrenceOnPage else 0,
            )
        }
    }

    fun clear() {
        docs = emptyList()
    }

    fun indexOf(uri: String): Int = docs.indexOfFirst { it.uri == uri }

    /** The document [delta] steps from [uri] (wrapping), or null if [uri] isn't in the list. */
    fun neighbor(uri: String, delta: Int): Doc? {
        val list = docs
        val i = list.indexOfFirst { it.uri == uri }
        if (i < 0 || list.size < 2) return null
        return list[((i + delta) % list.size + list.size) % list.size]
    }
}
