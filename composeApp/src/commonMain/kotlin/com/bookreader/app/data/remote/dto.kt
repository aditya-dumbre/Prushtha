package com.bookreader.app.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(val email: String, val password: String, val displayName: String)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RefreshRequest(val refreshToken: String)

@Serializable
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String,
    val displayName: String
)

@Serializable
data class BookResponse(
    val id: String,
    val title: String,
    val author: String,
    val coverUrl: String?,
    val fileType: String,
    val fileSizeBytes: Long,
    val createdAt: String
)

@Serializable
data class CreateBookRequest(val title: String, val author: String, val fileType: String)

@Serializable
data class DownloadUrlResponse(val url: String)

@Serializable
data class ProgressRequest(
    val lastPage: Int,
    val lastPosition: Double,
    val progressPercent: Double,
    val lastSyncedAt: String
)

@Serializable
data class ProgressResponse(
    val bookId: String,
    val lastPage: Int,
    val lastPosition: Double,
    val progressPercent: Double,
    val lastSyncedAt: String
)
