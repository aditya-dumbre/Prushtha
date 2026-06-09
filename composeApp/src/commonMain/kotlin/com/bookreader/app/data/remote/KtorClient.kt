package com.bookreader.app.data.remote

import com.bookreader.app.platform.TokenStore
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

const val BASE_URL = "http://10.0.2.2:8080"   // Android emulator → localhost

fun createKtorClient(tokenStore: TokenStore, baseUrl: String = BASE_URL): HttpClient {
    val client = HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true; isLenient = true })
        }
        install(Logging) {
            level = LogLevel.HEADERS
        }
        install(DefaultRequest) {
            url(baseUrl)
            contentType(ContentType.Application.Json)
        }
        install(Auth) {
            bearer {
                loadTokens {
                    BearerTokens(
                        accessToken = tokenStore.getAccessToken() ?: "",
                        refreshToken = tokenStore.getRefreshToken() ?: ""
                    )
                }
                refreshTokens {
                    val refreshToken = oldTokens?.refreshToken ?: return@refreshTokens null
                    val response = client.post("/api/auth/refresh") {
                        markAsRefreshTokenRequest()
                        setBody(RefreshRequest(refreshToken))
                    }
                    if (response.status == HttpStatusCode.OK) {
                        val body = response.body<AuthResponse>()
                        tokenStore.save(body.accessToken, body.refreshToken)
                        BearerTokens(body.accessToken, body.refreshToken)
                    } else {
                        tokenStore.clear()
                        null  // triggers session expiry
                    }
                }
                sendWithoutRequest { request ->
                    val path = request.url.encodedPath
                    path.startsWith("/api") && !path.contains("/auth")
                }
            }
        }
    }
    return client
}
