package com.bookreader.backend.progress

data class ProgressRequest(
    val lastPage: Int,
    val lastPosition: Double,
    val progressPercent: Double,
    val lastSyncedAt: String
)

data class ProgressResponse(
    val bookId: String,
    val lastPage: Int,
    val lastPosition: Double,
    val progressPercent: Double,
    val lastSyncedAt: String
)

fun ReadingProgressEntity.toResponse() = ProgressResponse(
    bookId = bookId,
    lastPage = lastPage,
    lastPosition = lastPosition,
    progressPercent = progressPercent,
    lastSyncedAt = lastSyncedAt.toString()
)
