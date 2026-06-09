package com.bookreader.app.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class Book(
    val id: String,
    val title: String,
    val author: String,
    val coverUrl: String?,
    val fileType: String,
    val fileSizeBytes: Long,
    val createdAt: String,
    val localFilePath: String? = null,
    val progressPercent: Double = 0.0
)

@Serializable
data class ReadingProgress(
    val bookId: String,
    val lastPage: Int,
    val lastPosition: Double,
    val progressPercent: Double,
    val lastSyncedAt: Long,
    val isDirty: Boolean = false
)

@Serializable
data class User(
    val userId: String,
    val email: String,
    val displayName: String
)

sealed class AuthState {
    data class Authenticated(val user: User, val accessToken: String) : AuthState()
    object LoggedOut : AuthState()
    object Loading : AuthState()
}

sealed class DownloadState {
    object Idle : DownloadState()
    data class Downloading(val progressPercent: Float) : DownloadState()
    data class Done(val localPath: String) : DownloadState()
    data class Error(val message: String) : DownloadState()
}
