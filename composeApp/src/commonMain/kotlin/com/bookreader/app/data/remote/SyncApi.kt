package com.bookreader.app.data.remote

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*

class SyncApi(private val client: HttpClient) {
    suspend fun getAllProgress(): List<ProgressResponse> =
        client.get("/api/sync/progress").body()

    suspend fun upsertProgress(bookId: String, req: ProgressRequest): ProgressResponse =
        client.put("/api/sync/progress/$bookId") { setBody(req) }.body()
}
