package com.bookreader.app.platform

import java.io.File

actual val cacheDir: String by lazy {
    val base = when {
        // Windows
        System.getenv("APPDATA") != null ->
            "${System.getenv("APPDATA")}\\BookReader\\cache"
        // macOS
        System.getProperty("os.name").contains("Mac", ignoreCase = true) ->
            "${System.getProperty("user.home")}/Library/Caches/BookReader"
        // Linux / XDG
        else -> {
            val xdg = System.getenv("XDG_CACHE_HOME")
                ?: "${System.getProperty("user.home")}/.cache"
            "$xdg/bookreader"
        }
    }
    // Ensure directory exists on first access
    File(base).mkdirs()
    // TODO(v2): Replace with FileKit or equivalent cross-platform path utility when stable.
    base
}

actual fun deleteFile(path: String) {
    File(path).delete()
}

actual fun fileExists(path: String): Boolean {
    return File(path).exists()
}

actual val booksDir: String by lazy {
    val base = when {
        System.getenv("APPDATA") != null ->
            "${System.getenv("APPDATA")}\\BookReader\\books"
        System.getProperty("os.name").contains("Mac", ignoreCase = true) ->
            "${System.getProperty("user.home")}/Library/Application Support/BookReader/books"
        else ->
            "${System.getProperty("user.home")}/.local/share/bookreader/books"
    }
    File(base).mkdirs()
    base
}

actual fun writeBytes(path: String, bytes: ByteArray) {
    File(path).writeBytes(bytes)
}

