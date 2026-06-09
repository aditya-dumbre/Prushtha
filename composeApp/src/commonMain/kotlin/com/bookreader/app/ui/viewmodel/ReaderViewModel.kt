package com.bookreader.app.ui.viewmodel

import com.bookreader.app.data.repo.BookRepository
import com.bookreader.app.data.repo.SyncRepository
import com.bookreader.app.domain.models.Book
import com.bookreader.db.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ReaderViewModel(
    private val book: Book,
    private val db: AppDatabase,
    private val syncRepo: SyncRepository
) {
    private val scope = CoroutineScope(Dispatchers.Default)

    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage

    private val _fontSize = MutableStateFlow(16f)
    val fontSize: StateFlow<Float> = _fontSize

    private val _theme = MutableStateFlow(ReaderTheme.DARK)
    val theme: StateFlow<ReaderTheme> = _theme

    init {
        scope.launch {
            runCatching { syncRepo.sync() }
            val progress = db.progressQueries.getProgress(book.id).executeAsOneOrNull()
            _currentPage.value = progress?.last_page?.toInt() ?: 0
        }
    }

    fun setPage(page: Int) {
        _currentPage.value = page
        saveProgress(page)
    }

    fun increaseFontSize() { _fontSize.value = (_fontSize.value + 2f).coerceAtMost(32f) }
    fun decreaseFontSize() { _fontSize.value = (_fontSize.value - 2f).coerceAtLeast(10f) }
    fun cycleTheme() {
        _theme.value = when (_theme.value) {
            ReaderTheme.DARK  -> ReaderTheme.LIGHT
            ReaderTheme.LIGHT -> ReaderTheme.SEPIA
            ReaderTheme.SEPIA -> ReaderTheme.DARK
        }
    }

    private fun saveProgress(page: Int) {
        scope.launch {
            db.progressQueries.upsertProgress(
                book.id, page.toLong(), 0.0,
                page.toDouble(),
                System.currentTimeMillis(), 1L
            )
            runCatching { syncRepo.sync() }
        }
    }
}

enum class ReaderTheme { DARK, LIGHT, SEPIA }
