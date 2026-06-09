package com.bookreader.backend.progress

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "reading_progress")
data class ReadingProgressEntity(
    @Id
    val bookId: String = "",
    val userId: String = "",
    val lastPage: Int = 0,
    val lastPosition: Double = 0.0,
    val progressPercent: Double = 0.0,
    val lastSyncedAt: Instant = Instant.now()
)
