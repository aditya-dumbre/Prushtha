package com.bookreader.backend.book

data class CreateBookRequest(
    val title: String,
    val author: String,
    val fileType: String
)

data class BookResponse(
    val id: String,
    val title: String,
    val author: String,
    val coverUrl: String?,
    val fileType: String,
    val fileSizeBytes: Long,
    val createdAt: String
)

fun BookEntity.toResponse() = BookResponse(
    id = id,
    title = title,
    author = author,
    coverUrl = coverUrl,
    fileType = fileType,
    fileSizeBytes = fileSizeBytes,
    createdAt = createdAt.toString()
)
