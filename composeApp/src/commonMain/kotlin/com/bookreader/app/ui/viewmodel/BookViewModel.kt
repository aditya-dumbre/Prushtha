package com.bookreader.app.ui.viewmodel

import com.bookreader.app.data.repo.BookRepository
import com.bookreader.app.data.repo.SyncRepository
import com.bookreader.app.domain.models.Book
import com.bookreader.app.domain.models.DownloadState
import com.bookreader.app.platform.PlatformFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class UploadState {
    object Idle : UploadState()
    data class Loading(val progress: Float) : UploadState()
    object Success : UploadState()
    data class Error(val message: String) : UploadState()
}

class BookViewModel(
    private val bookRepo: BookRepository,
    private val syncRepo: SyncRepository
) {
    private val scope = CoroutineScope(Dispatchers.Default)

    private val _books = MutableStateFlow<List<Book>>(emptyList())
    val books: StateFlow<List<Book>> = _books

    private val _downloadState = MutableStateFlow<Map<String, DownloadState>>(emptyMap())
    val downloadState: StateFlow<Map<String, DownloadState>> = _downloadState

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _uploadState = MutableStateFlow<UploadState>(UploadState.Idle)
    val uploadState: StateFlow<UploadState> = _uploadState

    fun loadBooks() {
        scope.launch {
            _books.value = bookRepo.getBooksFromCache()
            runCatching {
                _books.value = bookRepo.fetchAndCacheBooks()
                syncRepo.sync()
            }.onFailure { _error.value = it.message }
        }
    }

    fun downloadBook(bookId: String) {
        println("[BookViewModel] downloadBook called for bookId: $bookId")
        scope.launch {
            try {
                bookRepo.downloadBook(bookId).collect { state ->
                    println("[BookViewModel] downloadBook state update for $bookId: $state")
                    _downloadState.value = _downloadState.value + (bookId to state)
                    if (state is DownloadState.Done) {
                        loadBooks()
                    }
                }
            } catch (t: Throwable) {
                println("[BookViewModel] downloadBook flow collection failed: ${t.message}")
                t.printStackTrace()
            }
        }
    }

    fun deleteBook(bookId: String) {
        scope.launch {
            runCatching { bookRepo.deleteBook(bookId) }
                .onSuccess { loadBooks() }
                .onFailure { _error.value = it.message }
        }
    }

    fun addBook(title: String, author: String, file: PlatformFile) {
        scope.launch {
            if (title.isBlank()) {
                _uploadState.value = UploadState.Error("Title cannot be blank")
                return@launch
            }
            if (file.bytes.isEmpty()) {
                _uploadState.value = UploadState.Error("File is empty")
                return@launch
            }
            _uploadState.value = UploadState.Loading(0f)
            runCatching {
                bookRepo.addBook(title, author, file.fileType, file.bytes) { progress ->
                    _uploadState.value = UploadState.Loading(progress)
                }
            }.onSuccess {
                _uploadState.value = UploadState.Success
                loadBooks()
            }.onFailure {
                _uploadState.value = UploadState.Error(it.message ?: "Upload failed")
            }
        }
    }

    fun resetUploadState() {
        _uploadState.value = UploadState.Idle
    }
}

