package com.bookreader.backend.book

import com.bookreader.backend.user.UserEntity
import com.bookreader.backend.progress.ReadingProgressRepository
import io.minio.GetPresignedObjectUrlArgs
import io.minio.MinioClient
import io.minio.PutObjectArgs
import io.minio.RemoveObjectArgs
import io.minio.http.Method
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.util.concurrent.TimeUnit

@Service
class BookService(
    private val bookRepository: BookRepository,
    private val minioClient: MinioClient,
    private val readingProgressRepository: ReadingProgressRepository,
    @Value("\${app.minio.bucket}") private val bucket: String,
    @Value("\${app.minio.presigned-url-expiry-minutes}") private val presignedExpiryMinutes: Int
) {
    fun listBooks(user: UserEntity): List<BookResponse> =
        bookRepository.findAllByUserId(user.id).map { it.toResponse() }

    fun createBook(user: UserEntity, req: CreateBookRequest): BookResponse {
        val minioKey = "${user.id}/${System.currentTimeMillis()}_${req.title.replace(" ","_")}.${req.fileType}"
        val book = bookRepository.save(
            BookEntity(
                userId = user.id,
                title = req.title,
                author = req.author,
                minioKey = minioKey,
                fileType = req.fileType
            )
        )
        return book.toResponse()
    }

    fun uploadFile(user: UserEntity, bookId: String, file: MultipartFile): BookResponse {
        val book = bookRepository.findByIdAndUserId(bookId, user.id)
            ?: throw NoSuchElementException("Book not found")
        minioClient.putObject(
            PutObjectArgs.builder()
                .bucket(bucket)
                .`object`(book.minioKey)
                .stream(file.inputStream, file.size, -1)
                .contentType(file.contentType ?: "application/octet-stream")
                .build()
        )
        val updated = bookRepository.save(book.copy(fileSizeBytes = file.size))
        return updated.toResponse()
    }

    fun getDownloadUrl(user: UserEntity, bookId: String): String {
        val book = bookRepository.findByIdAndUserId(bookId, user.id)
            ?: throw NoSuchElementException("Book not found")
        return minioClient.getPresignedObjectUrl(
            GetPresignedObjectUrlArgs.builder()
                .method(Method.GET)
                .bucket(bucket)
                .`object`(book.minioKey)
                .expiry(presignedExpiryMinutes, TimeUnit.MINUTES)
                .build()
        )
    }

    fun deleteBook(user: UserEntity, bookId: String) {
        val book = bookRepository.findByIdAndUserId(bookId, user.id)
            ?: throw NoSuchElementException("Book not found")
        try {
            minioClient.removeObject(
                RemoveObjectArgs.builder().bucket(bucket).`object`(book.minioKey).build()
            )
        } catch (e: Exception) {
            println("MinIO object removal failed during book deletion: ${e.message}")
        }
        
        // Clean up reading progress if exists to prevent DB constraints from blocking deletion
        if (readingProgressRepository.existsById(bookId)) {
            readingProgressRepository.deleteById(bookId)
        }
        
        bookRepository.delete(book)
    }
}
