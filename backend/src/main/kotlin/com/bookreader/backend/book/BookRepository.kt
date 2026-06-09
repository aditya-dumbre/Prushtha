package com.bookreader.backend.book

import org.springframework.data.jpa.repository.JpaRepository

interface BookRepository : JpaRepository<BookEntity, String> {
    fun findAllByUserId(userId: String): List<BookEntity>
    fun findByIdAndUserId(id: String, userId: String): BookEntity?
}
