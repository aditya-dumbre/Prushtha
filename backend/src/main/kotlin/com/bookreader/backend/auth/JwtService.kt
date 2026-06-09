package com.bookreader.backend.auth

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.Date
import javax.crypto.SecretKey

@Service
class JwtService(
    @Value("\${app.jwt.secret}") private val secret: String,
    @Value("\${app.jwt.expiry-ms}") private val expiryMs: Long,
    @Value("\${app.jwt.refresh-expiry-ms}") private val refreshExpiryMs: Long
) {
    private val key: SecretKey by lazy {
        Keys.hmacShaKeyFor(secret.toByteArray())
    }

    fun generateAccessToken(userId: String, email: String): String =
        buildToken(userId, email, expiryMs)

    fun generateRefreshToken(userId: String, email: String): String =
        buildToken(userId, email, refreshExpiryMs)

    private fun buildToken(userId: String, email: String, expiry: Long): String =
        Jwts.builder()
            .subject(userId)
            .claim("email", email)
            .issuedAt(Date())
            .expiration(Date(System.currentTimeMillis() + expiry))
            .signWith(key)
            .compact()

    fun extractUserId(token: String): String =
        Jwts.parser().verifyWith(key).build()
            .parseSignedClaims(token).payload.subject

    fun isValid(token: String): Boolean = runCatching {
        Jwts.parser().verifyWith(key).build().parseSignedClaims(token)
        true
    }.getOrDefault(false)
}
