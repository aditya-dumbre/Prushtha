package com.bookreader.backend.book

import com.bookreader.backend.user.UserEntity
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/books")
class BookController(
    private val bookService: BookService,
    @Value("\${app.public-host}") private val publicHost: String
) {

    @GetMapping
    fun list(@AuthenticationPrincipal user: UserEntity): ResponseEntity<List<BookResponse>> =
        ResponseEntity.ok(bookService.listBooks(user))

    @PostMapping
    fun create(
        @AuthenticationPrincipal user: UserEntity,
        @RequestBody req: CreateBookRequest
    ): ResponseEntity<BookResponse> =
        ResponseEntity.ok(bookService.createBook(user, req))

    @PostMapping("/{id}/upload")
    fun upload(
        @AuthenticationPrincipal user: UserEntity,
        @PathVariable id: String,
        @RequestParam("file") file: MultipartFile
    ): ResponseEntity<BookResponse> =
        ResponseEntity.ok(bookService.uploadFile(user, id, file))

    @GetMapping("/{id}/download-url")
    fun downloadUrl(
        @AuthenticationPrincipal user: UserEntity,
        @PathVariable id: String
    ): ResponseEntity<Map<String, String>> {
        val originalUrl = bookService.getDownloadUrl(user, id)
        
        val patchedUrl = if (originalUrl.contains("://localhost") || originalUrl.contains("://127.0.0.1")) {
            originalUrl.replace("://localhost", "://$publicHost")
                       .replace("://127.0.0.1", "://$publicHost")
        } else {
            originalUrl
        }
        
        return ResponseEntity.ok(mapOf("url" to patchedUrl))
    }

    @DeleteMapping("/{id}")
    fun delete(
        @AuthenticationPrincipal user: UserEntity,
        @PathVariable id: String
    ): ResponseEntity<Void> {
        bookService.deleteBook(user, id)
        return ResponseEntity.noContent().build()
    }
}
