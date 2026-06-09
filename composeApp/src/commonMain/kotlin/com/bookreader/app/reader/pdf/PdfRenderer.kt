package com.bookreader.app.reader.pdf

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Platform-specific PDF renderer.
 * Android: android.graphics.pdf.PdfRenderer (API 21+). No text selection.
 * Desktop: Apache PDFBox.
 */
expect class PdfRenderer(filePath: String) : AutoCloseable {
    val pageCount: Int
    fun getPageSize(pageIndex: Int): Pair<Int, Int>
    fun renderPage(pageIndex: Int, width: Int, height: Int): ImageBitmap
    override fun close()
}
