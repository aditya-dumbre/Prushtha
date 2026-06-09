package com.bookreader.app.reader.pdf

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer as AndroidPdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

actual class PdfRenderer actual constructor(filePath: String) : AutoCloseable {
    private val fd = ParcelFileDescriptor.open(File(filePath), ParcelFileDescriptor.MODE_READ_ONLY)
    private val renderer = AndroidPdfRenderer(fd)

    actual val pageCount: Int get() = renderer.pageCount

    actual fun getPageSize(pageIndex: Int): Pair<Int, Int> {
        val page = renderer.openPage(pageIndex)
        val size = Pair(page.width, page.height)
        page.close()
        return size
    }

    actual fun renderPage(pageIndex: Int, width: Int, height: Int): ImageBitmap {
        val page = renderer.openPage(pageIndex)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(android.graphics.Color.WHITE)
        page.render(bitmap, null, null, AndroidPdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        page.close()
        return bitmap.asImageBitmap()
    }

    actual override fun close() {
        renderer.close()
        fd.close()
    }
}
