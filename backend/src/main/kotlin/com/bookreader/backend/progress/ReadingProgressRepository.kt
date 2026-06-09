package com.bookreader.backend.progress

import org.springframework.data.jpa.repository.JpaRepository

interface ReadingProgressRepository : JpaRepository<ReadingProgressEntity, String> {
    fun findAllByUserId(userId: String): List<ReadingProgressEntity>
    fun findByBookIdAndUserId(bookId: String, userId: String): ReadingProgressEntity?
}
