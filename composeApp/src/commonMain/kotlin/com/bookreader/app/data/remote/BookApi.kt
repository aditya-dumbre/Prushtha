package com.bookreader.app.data.remote

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.onUpload
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*
import io.ktor.http.*

class BookApi(private val client: HttpClient) {
    suspend fun listBooks(): List<BookResponse> {
        val response = client.get("/api/books")
        if (!response.status.isSuccess()) {
            throw Exception("Server returned ${response.status.value}: ${response.status.description}")
        }
        return response.body()
    }

    suspend fun createBook(req: CreateBookRequest): BookResponse {
        val response = client.post("/api/books") { setBody(req) }
        if (!response.status.isSuccess()) {
            throw Exception("Server returned ${response.status.value}: ${response.status.description}")
        }
        return response.body()
    }

    suspend fun uploadBookFile(
        bookId: String,
        fileName: String,
        fileBytes: ByteArray,
        onProgress: (Float) -> Unit
    ): BookResponse {
        val response = client.post("/api/books/$bookId/upload") {
            headers.remove(HttpHeaders.ContentType)
            onUpload { bytesSent, totalBytes ->
                if (totalBytes > 0) {
                    onProgress(bytesSent.toFloat() / totalBytes.toFloat())
                }
            }
            setBody(MultiPartFormDataContent(
                formData {
                    append("file", fileBytes, Headers.build {
                        append(HttpHeaders.ContentType, "application/octet-stream")
                        append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                    })
                }
            ))
        }
        if (!response.status.isSuccess()) {
            throw Exception("Server returned ${response.status.value}: ${response.status.description}")
        }
        return response.body()
    }

    suspend fun getDownloadUrl(bookId: String): String {
        val response: HttpResponse = client.get("/api/books/$bookId/download-url")
        if (!response.status.isSuccess()) {
            throw Exception("Server returned ${response.status.value}: ${response.status.description}")
        }
        val urlResponse: DownloadUrlResponse = response.body()
        return urlResponse.url
    }

    suspend fun deleteBook(bookId: String) {
        val response = client.delete("/api/books/$bookId")
        if (!response.status.isSuccess()) {
            throw Exception("Server returned ${response.status.value}: ${response.status.description}")
        }
    }
}


