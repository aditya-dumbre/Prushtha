package com.bookreader.app.reader.pdf

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.apache.pdfbox.Loader
import org.apache.pdfbox.rendering.PDFRenderer
import org.apache.pdfbox.rendering.ImageType
import java.io.File

actual class PdfRenderer actual constructor(filePath: String) : AutoCloseable {
    private val document = Loader.loadPDF(File(filePath))
    private val renderer = PDFRenderer(document)

    actual val pageCount: Int get() = document.numberOfPages

    actual fun getPageSize(pageIndex: Int): Pair<Int, Int> {
        val page = document.getPage(pageIndex)
        val cropBox = page.cropBox
        return Pair(cropBox.width.toInt(), cropBox.height.toInt())
    }

    actual fun renderPage(pageIndex: Int, width: Int, height: Int): ImageBitmap {
        val image = renderer.renderImageWithDPI(pageIndex, 150f, ImageType.RGB)
        return image.toComposeImageBitmap()
    }

    actual override fun close() {
        document.close()
    }
}
