package com.bookreader.backend.auth

import com.bookreader.backend.user.UserEntity
import com.bookreader.backend.user.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService
) {
    fun register(req: RegisterRequest): AuthResponse {
        if (userRepository.existsByEmail(req.email))
            throw IllegalArgumentException("Email already registered")
        val user = userRepository.save(
            UserEntity(
                email = req.email,
                passwordHash = passwordEncoder.encode(req.password),
                displayName = req.displayName
            )
        )
        return buildAuthResponse(user)
    }

    fun login(req: LoginRequest): AuthResponse {
        val user = userRepository.findByEmail(req.email)
            .orElseThrow { IllegalArgumentException("Invalid credentials") }
        if (!passwordEncoder.matches(req.password, user.passwordHash))
            throw IllegalArgumentException("Invalid credentials")
        return buildAuthResponse(user)
    }

    fun refresh(req: RefreshRequest): AuthResponse {
        if (!jwtService.isValid(req.refreshToken))
            throw IllegalArgumentException("Invalid refresh token")
        val userId = jwtService.extractUserId(req.refreshToken)
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found") }
        return buildAuthResponse(user)
    }

    private fun buildAuthResponse(user: UserEntity) = AuthResponse(
        accessToken = jwtService.generateAccessToken(user.id, user.email),
        refreshToken = jwtService.generateRefreshToken(user.id, user.email),
        userId = user.id,
        email = user.email,
        displayName = user.displayName
    )
}
