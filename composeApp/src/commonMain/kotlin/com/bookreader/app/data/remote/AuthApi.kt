package com.bookreader.app.data.remote

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*

class AuthApi(private val client: HttpClient) {
    suspend fun register(req: RegisterRequest): AuthResponse {
        val response = client.post("/api/auth/register") { setBody(req) }
        if (!response.status.isSuccess()) {
            val errorText = response.bodyAsText()
            val message = extractMessage(errorText)
            throw Exception(message ?: "Registration failed: ${response.status.description}")
        }
        return response.body()
    }

suspend fun login(req: LoginRequest): AuthResponse {
    val response = client.post("/api/auth/login") { setBody(req) }

    if (!response.status.isSuccess()) {
        val errorText = response.bodyAsText()
        val message = extractMessage(errorText)

        if (
            message != null &&
            (
                message.contains("credentials", ignoreCase = true) ||
                message.contains("not found", ignoreCase = true) ||
                response.status == HttpStatusCode.Unauthorized ||
                response.status == HttpStatusCode.BadRequest
            )
        ) {
            throw Exception(
                "We couldn’t sign you in. Please check your email and password, or create an account if you’re new."
            )
        }

        throw Exception(
            message ?: "We couldn’t find your account. Please sign up first if you’re new."
        )
    }

    return response.body()
}

    private fun extractMessage(json: String): String? {
        return try {
            val regex = """"message"\s*:\s*"([^"]+)"""".toRegex()
            regex.find(json)?.groupValues?.get(1)
        } catch (e: Exception) {
            null
        }
    }
}
