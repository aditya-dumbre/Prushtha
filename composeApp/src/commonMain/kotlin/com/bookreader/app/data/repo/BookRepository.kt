package com.bookreader.app.data.repo

import com.bookreader.app.data.remote.BookApi
import com.bookreader.app.data.remote.CreateBookRequest
import com.bookreader.app.domain.models.Book
import com.bookreader.app.domain.models.DownloadState
import com.bookreader.app.platform.booksDir
import com.bookreader.app.platform.deleteFile
import com.bookreader.app.platform.fileExists
import com.bookreader.app.platform.writeBytes
import com.bookreader.db.AppDatabase
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.client.call.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class BookRepository(
    private val bookApi: BookApi,
    private val db: AppDatabase,
    private val httpClient: HttpClient
) {

    suspend fun fetchAndCacheBooks(): List<Book> {
        val remote = bookApi.listBooks()
        val remoteIds = remote.map { it.id }.toSet()

        // 1. Delete orphan local books (present in local DB but not on server)
        val localBooks = db.bookQueries.getAllBooks().executeAsList()
        localBooks.forEach { local ->
            if (!remoteIds.contains(local.id)) {
                local.file_path?.let { deleteFile(it) }
                db.bookQueries.deleteBook(local.id)
            }
        }

        // 2. Insert or update remote books
        remote.forEach { dto ->
            val existing = db.bookQueries.getBookById(dto.id).executeAsOneOrNull()
            var filePath = existing?.file_path
            if (filePath != null && !fileExists(filePath)) {
                filePath = null
            }
            db.bookQueries.insertBook(
                dto.id, dto.title, dto.author, dto.coverUrl,
                filePath,
                dto.fileType, "", System.currentTimeMillis()
            )
        }
        return getBooksFromCache()
    }

    fun getBooksFromCache(): List<Book> =
        db.bookQueries.getAllBooks().executeAsList().map { entity ->
            val progress = db.progressQueries.getProgress(entity.id).executeAsOneOrNull()
            Book(
                id = entity.id,
                title = entity.title,
                author = entity.author,
                coverUrl = entity.cover_url,
                fileType = entity.file_type,
                fileSizeBytes = 0L,
                createdAt = entity.created_at.toString(),
                localFilePath = entity.file_path,
                progressPercent = progress?.progress_percent ?: 0.0
            )
        }

    /**
     * Downloads a book file from MinIO via a short-lived presigned URL.
     * Always fetches a fresh URL immediately before streaming.
     * Retries once on HTTP 403 (expired URL).
     */
    fun downloadBook(bookId: String): Flow<DownloadState> = flow {
        emit(DownloadState.Downloading(0f))
        try {
            val localPath = streamToCache(bookId)
            db.bookQueries.updateFilePath(localPath, bookId)
            emit(DownloadState.Done(localPath))
        } catch (e: Exception) {
            e.printStackTrace()
            emit(DownloadState.Error(e.message ?: "Download failed"))
        }
    }

    private suspend fun streamToCache(bookId: String): String {
        var url = bookApi.getDownloadUrl(bookId)
        return try {
            doStream(url, bookId)
        } catch (e: Exception) {
            if (e.message?.contains("403") == true) {
                url = bookApi.getDownloadUrl(bookId)  // re-fetch on 403
                doStream(url, bookId)
            } else throw e
        }
    }

    private suspend fun doStream(url: String, bookId: String): String {
        val book = db.bookQueries.getBookById(bookId).executeAsOneOrNull()
            ?: throw Exception("Book not found in local DB")
        val fileName = "${bookId}.${book.file_type}"
        val filePath = "$booksDir/$fileName"
        println("[doStream] Requesting URL: $url")
        val response = httpClient.get(url) {
            headers.remove(HttpHeaders.ContentType)
        }
        println("[doStream] Response Status: ${response.status}")
        println("[doStream] Request URL: ${response.request.url}")
        println("[doStream] Request Headers: ${response.request.headers.entries()}")
        if (response.status != HttpStatusCode.OK)
            throw Exception("HTTP ${response.status.value}")
        val bytes = response.body<ByteArray>()
        // Write to file using platform file IO
        writeBytes(filePath, bytes)
        return filePath
    }

    suspend fun deleteBook(bookId: String) {
        val book = db.bookQueries.getBookById(bookId).executeAsOneOrNull()
        book?.file_path?.let { deleteFile(it) }
        try {
            bookApi.deleteBook(bookId)
        } catch (e: Exception) {
            println("[BookRepository] Remote deleteBook failed: ${e.message}")
        }
        db.bookQueries.deleteBook(bookId)
        db.progressQueries.deleteProgress(bookId)
    }

    suspend fun addBook(
        title: String,
        author: String,
        fileType: String,
        fileBytes: ByteArray,
        onProgress: (Float) -> Unit
    ) {
        var createdId: String? = null
        var localPath: String? = null
        try {
            // 1. Create on remote
            val dto = bookApi.createBook(CreateBookRequest(title, author, fileType))
            createdId = dto.id

            // 2. Upload file to remote
            bookApi.uploadBookFile(dto.id, "${dto.title}.$fileType", fileBytes, onProgress)

            // 3. Save file to local storage
            val path = "$booksDir/${dto.id}.$fileType"
            localPath = path
            writeBytes(path, fileBytes)

            // 4. Cache book in SQLite database
            db.bookQueries.insertBook(
                dto.id, dto.title, dto.author, dto.coverUrl,
                path, dto.fileType, "", System.currentTimeMillis()
            )
        } catch (e: Exception) {
            // Rollback remote metadata if upload fails
            if (createdId != null) {
                runCatching { bookApi.deleteBook(createdId) }
            }
            // Clean up local orphaned file if DB write fails
            if (localPath != null) {
                runCatching { deleteFile(localPath) }
            }
            throw e
        }
    }
}
