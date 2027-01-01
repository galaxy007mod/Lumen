package com.lumen.app.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.transform

/**
 * Emits the first value at once, then at most one value per [periodMs], always
 * ending on the newest. Room re-emits a whole table on every row write, so while
 * indexing thousands of documents an unthrottled collector re-sorts and
 * recomposes the library (and wakes the CPU) several times a second.
 */
fun <T> Flow<T>.throttleLatest(periodMs: Long): Flow<T> = conflate().transform { value ->
    emit(value)
    delay(periodMs)
}
