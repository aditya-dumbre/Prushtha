package com.bookreader.backend.user

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "users")
data class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val id: String = "",
    @Column(unique = true, nullable = false)
    val email: String = "",
    @Column(nullable = false)
    val passwordHash: String = "",
    val displayName: String = "",
    val createdAt: Instant = Instant.now()
)
