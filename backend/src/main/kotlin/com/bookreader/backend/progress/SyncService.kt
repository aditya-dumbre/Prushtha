package com.bookreader.backend.progress

import com.bookreader.backend.user.UserEntity
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class SyncService(private val progressRepository: ReadingProgressRepository) {

    fun getAllProgress(user: UserEntity): List<ProgressResponse> =
        progressRepository.findAllByUserId(user.id).map { it.toResponse() }

    fun upsertProgress(user: UserEntity, bookId: String, req: ProgressRequest): ProgressResponse {
        val existing = progressRepository.findByBookIdAndUserId(bookId, user.id)
        val incoming = Instant.parse(req.lastSyncedAt)
        // Last-write-wins: only update if incoming timestamp is newer
        if (existing != null && existing.lastSyncedAt >= incoming) {
            return existing.toResponse()
        }
        val saved = progressRepository.save(
            ReadingProgressEntity(
                bookId = bookId,
                userId = user.id,
                lastPage = req.lastPage,
                lastPosition = req.lastPosition,
                progressPercent = req.progressPercent,
                lastSyncedAt = incoming
            )
        )
        return saved.toResponse()
    }
}
