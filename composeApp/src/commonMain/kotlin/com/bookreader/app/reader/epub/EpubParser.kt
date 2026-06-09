package com.bookreader.app.reader.epub

import org.jsoup.Jsoup
import java.io.File
import java.util.zip.ZipFile

data class EpubChapter(val title: String, val content: List<EpubBlock>)

sealed class EpubBlock {
    data class Heading(val text: String, val level: Int) : EpubBlock()
    data class Paragraph(val text: String) : EpubBlock()
    data class Bold(val text: String) : EpubBlock()
    data class Italic(val text: String) : EpubBlock()
    data class Blank(val lines: Int = 1) : EpubBlock()
}

/**
 * Scoped EPUB 2/3 parser.
 * Supported: spine chapter extraction, headings (h1-h4), paragraphs, bold, italic.
 * NOT supported (v1): CSS layout, SVG, MathML, RTL, image embedding.
 */
object EpubParser {
    fun parse(filePath: String): List<EpubChapter> {
        val zip = ZipFile(File(filePath))
        val entries = zip.entries().toList().associateBy { it.name }

        // Find container.xml to locate content.opf
        val containerEntry = entries["META-INF/container.xml"]
            ?: return emptyList()
        val containerXml = zip.getInputStream(containerEntry).reader().readText()
        val opfPath = Jsoup.parse(containerXml, "", org.jsoup.parser.Parser.xmlParser())
            .select("rootfile").attr("full-path")

        // Parse content.opf
        val opfEntry = entries[opfPath] ?: return emptyList()
        val opfXml = zip.getInputStream(opfEntry).reader().readText()
        val opfDoc = Jsoup.parse(opfXml, "", org.jsoup.parser.Parser.xmlParser())

        // Build manifest: id → href
        val opfDir = opfPath.substringBeforeLast("/", "")
        val manifest = opfDoc.select("item").associate {
            it.attr("id") to if (opfDir.isEmpty()) it.attr("href") else "$opfDir/${it.attr("href")}"
        }

        // Parse spine in order
        val spineRefs = opfDoc.select("itemref").map { it.attr("idref") }

        return spineRefs.mapIndexedNotNull { index, idref ->
            val href = manifest[idref] ?: return@mapIndexedNotNull null
            val entry = entries[href] ?: return@mapIndexedNotNull null
            val html = zip.getInputStream(entry).reader().readText()
            val doc = Jsoup.parse(html)
            val title = doc.select("title").text().ifEmpty { "Chapter ${index + 1}" }
            val blocks = parseHtmlToBlocks(doc)
            EpubChapter(title, blocks)
        }
    }

    private fun parseHtmlToBlocks(doc: org.jsoup.nodes.Document): List<EpubBlock> {
        val blocks = mutableListOf<EpubBlock>()
        val body = doc.body() ?: return blocks
        for (element in body.select("h1,h2,h3,h4,p,br")) {
            when (element.tagName()) {
                "h1" -> blocks.add(EpubBlock.Heading(element.text(), 1))
                "h2" -> blocks.add(EpubBlock.Heading(element.text(), 2))
                "h3" -> blocks.add(EpubBlock.Heading(element.text(), 3))
                "h4" -> blocks.add(EpubBlock.Heading(element.text(), 4))
                "br" -> blocks.add(EpubBlock.Blank())
                "p"  -> {
                    val text = element.text()
                    if (text.isNotBlank()) {
                        // Check for predominant bold/italic (simplified)
                        when {
                            element.select("strong, b").text() == text ->
                                blocks.add(EpubBlock.Bold(text))
                            element.select("em, i").text() == text ->
                                blocks.add(EpubBlock.Italic(text))
                            else -> blocks.add(EpubBlock.Paragraph(text))
                        }
                    }
                }
            }
        }
        return blocks
    }
}
