package com.bookreader.app.platform

/**
 * Platform-specific network availability check.
 * Android: ConnectivityManager
 * Desktop: InetAddress.isReachable
 */
expect fun isNetworkAvailable(): Boolean

/**
 * Platform-specific cache directory path.
 * Android: context.cacheDir
 * Desktop: Windows=%APPDATA%\BookReader\cache, macOS=~/Library/Caches/BookReader, Linux=$XDG_CACHE_HOME/bookreader
 *
 * Directory is created on first access.
 * TODO(v2): Replace with FileKit when Compose MP adds cross-platform path utilities.
 */
expect val cacheDir: String

/**
 * Platform-specific persistent directory for storing book files.
 * Unlike cacheDir, this content is not cleared by the OS under storage pressure.
 */
expect val booksDir: String

/**
 * Delete a file at the given absolute path. No-op if file doesn't exist.
 */
expect fun deleteFile(path: String)

/**
 * Check if a file exists at the given absolute path.
 */
expect fun fileExists(path: String): Boolean

/**
 * Write raw bytes to a file path on disk.
 */
expect fun writeBytes(path: String, bytes: ByteArray)


