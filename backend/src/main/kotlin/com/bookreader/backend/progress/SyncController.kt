package com.bookreader.backend.progress

import com.bookreader.backend.user.UserEntity
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/sync")
class SyncController(private val syncService: SyncService) {

    @GetMapping("/progress")
    fun getAll(@AuthenticationPrincipal user: UserEntity): ResponseEntity<List<ProgressResponse>> =
        ResponseEntity.ok(syncService.getAllProgress(user))

    @PutMapping("/progress/{bookId}")
    fun upsert(
        @AuthenticationPrincipal user: UserEntity,
        @PathVariable bookId: String,
        @RequestBody req: ProgressRequest
    ): ResponseEntity<ProgressResponse> =
        ResponseEntity.ok(syncService.upsertProgress(user, bookId, req))
}
