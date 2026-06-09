package com.bookreader.backend.book

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "books")
data class BookEntity(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val author: String = "",
    val coverUrl: String? = null,
    val minioKey: String = "",
    val fileType: String = "",  // "pdf" | "epub"
    val fileSizeBytes: Long = 0L,
    val createdAt: Instant = Instant.now()
)
