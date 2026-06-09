package com.bookreader.app.data.repo

import com.bookreader.app.data.remote.ProgressRequest
import com.bookreader.app.data.remote.SyncApi
import com.bookreader.app.platform.isNetworkAvailable
import com.bookreader.db.AppDatabase
import kotlinx.datetime.Clock

class SyncRepository(
    private val syncApi: SyncApi,
    private val db: AppDatabase
) {
    /**
     * Sync strategy: last-write-wins.
     * Known Limitation: simultaneous offline edits on two devices → earlier timestamp's
     * progress is silently overwritten. No conflict UI in v1.
     */
    suspend fun sync() {
        if (!isNetworkAvailable()) return

        // 1. Fetch remote
        val remoteList = runCatching { syncApi.getAllProgress() }.getOrElse { return }

        // 2. Merge remote into local (remote wins if newer)
        remoteList.forEach { remote ->
            val local = db.progressQueries.getProgress(remote.bookId).executeAsOneOrNull()
            val remoteTs = runCatching {
                kotlinx.datetime.Instant.parse(remote.lastSyncedAt).toEpochMilliseconds()
            }.getOrDefault(0L)
            if (local == null || remoteTs > local.last_synced_at) {
                db.progressQueries.upsertProgress(
                    remote.bookId,
                    remote.lastPage.toLong(),
                    remote.lastPosition,
                    remote.progressPercent,
                    remoteTs,
                    0L
                )
            }
        }

        // 3. Push dirty local records
        val dirty = db.progressQueries.getDirtyProgress().executeAsList()
        dirty.forEach { local ->
            val ts = kotlinx.datetime.Instant.fromEpochMilliseconds(local.last_synced_at)
                .toString()
            runCatching {
                syncApi.upsertProgress(
                    local.book_id,
                    ProgressRequest(
                        lastPage = local.last_page.toInt(),
                        lastPosition = local.last_position,
                        progressPercent = local.progress_percent,
                        lastSyncedAt = ts
                    )
                )
                db.progressQueries.markProgressClean(local.book_id)
            }
        }
    }
}
