package com.bookreader.app.platform

import android.content.Context

private lateinit var appContext: Context

fun initAndroidPathContext(context: Context) {
    appContext = context.applicationContext
}

actual val cacheDir: String by lazy {
    val dir = appContext.cacheDir.resolve("bookreader")
    dir.mkdirs()
    dir.absolutePath
}

actual fun deleteFile(path: String) {
    java.io.File(path).delete()
}

actual fun fileExists(path: String): Boolean {
    return java.io.File(path).exists()
}

actual val booksDir: String by lazy {
    val dir = appContext.filesDir.resolve("books")
    dir.mkdirs()
    dir.absolutePath
}

actual fun writeBytes(path: String, bytes: ByteArray) {
    java.io.File(path).writeBytes(bytes)
}

