package com.bookreader.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.bookreader.app.domain.models.Book
import com.bookreader.app.reader.epub.EpubBlock
import com.bookreader.app.reader.epub.EpubChapter
import com.bookreader.app.reader.epub.EpubParser
import com.bookreader.app.reader.pdf.PdfRenderer
import com.bookreader.app.ui.theme.*
import com.bookreader.app.ui.viewmodel.ReaderTheme
import com.bookreader.app.ui.viewmodel.ReaderViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

data class ReaderScreen(val book: Book) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val readerViewModel: ReaderViewModel = koinInject { parametersOf(book) }
        val currentPage by readerViewModel.currentPage.collectAsState()
        val fontSize by readerViewModel.fontSize.collectAsState()
        val readerTheme by readerViewModel.theme.collectAsState()
        var showControls by remember { mutableStateOf(true) }

        val bgColor = when (readerTheme) {
            ReaderTheme.DARK -> ReaderBgDark
            ReaderTheme.LIGHT -> ReaderBgLight
            ReaderTheme.SEPIA -> ReaderBgSepia
        }
        val textColor = when (readerTheme) {
            ReaderTheme.DARK -> ReaderTextDark
            ReaderTheme.LIGHT -> ReaderTextLight
            ReaderTheme.SEPIA -> ReaderTextSepia
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .clickable(
                    indication = null,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                ) { showControls = !showControls }
        ) {
            val filePath = book.localFilePath
            if (filePath != null) {
                if (book.fileType == "pdf") {
                    PdfReaderContent(
                        filePath = filePath,
                        currentPage = currentPage,
                        onPageChange = { readerViewModel.setPage(it) },
                        bgColor = bgColor
                    )
                } else {
                    EpubReaderContent(
                        filePath = filePath,
                        currentPage = currentPage,
                        onPageChange = { readerViewModel.setPage(it) },
                        fontSize = fontSize,
                        textColor = textColor,
                        bgColor = bgColor
                    )
                }
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Book not downloaded yet.", color = textColor)
                }
            }

            // Top / Bottom control bars (auto-hide)
            AnimatedVisibility(
                visible = showControls,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                ReaderTopBar(
                    title = book.title,
                    onBack = { navigator.pop() },
                    onThemeToggle = { readerViewModel.cycleTheme() },
                    readerTheme = readerTheme,
                    bgColor = bgColor,
                    textColor = textColor
                )
            }
            AnimatedVisibility(
                visible = showControls,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                ReaderBottomBar(
                    fontSize = fontSize,
                    onIncrease = { readerViewModel.increaseFontSize() },
                    onDecrease = { readerViewModel.decreaseFontSize() },
                    bgColor = bgColor,
                    textColor = textColor
                )
            }
        }
    }
}

@Composable
private fun PdfReaderContent(
    filePath: String,
    currentPage: Int,
    onPageChange: (Int) -> Unit,
    bgColor: Color
) {
    val renderer = remember(filePath) {
        runCatching { PdfRenderer(filePath) }.getOrNull()
    }
    val pageCount = renderer?.pageCount ?: 0

    DisposableEffect(renderer) { onDispose { renderer?.close() } }

    if (renderer == null) {
        Box(Modifier.fillMaxSize().background(bgColor), contentAlignment = Alignment.Center) {
            Text("Failed to open PDF", color = Color.Red)
        }
        return
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = constraints.maxWidth
        val h = constraints.maxHeight

        val bitmap = remember(currentPage, w, h) {
            runCatching {
                val size = renderer.getPageSize(currentPage)
                val pageWidth = size.first.coerceAtLeast(1)
                val pageHeight = size.second.coerceAtLeast(1)
                val pageRatio = pageWidth.toFloat() / pageHeight.toFloat()
                val screenRatio = w.toFloat() / h.toFloat()

                val renderWidth: Int
                val renderHeight: Int
                if (pageRatio > screenRatio) {
                    renderWidth = w
                    renderHeight = (w / pageRatio).toInt()
                } else {
                    renderWidth = (h * pageRatio).toInt()
                    renderHeight = h
                }

                renderer.renderPage(
                    currentPage,
                    renderWidth.coerceAtLeast(1),
                    renderHeight.coerceAtLeast(1)
                )
            }.getOrNull()
        }

        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = "Page ${currentPage + 1}",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { if (currentPage > 0) onPageChange(currentPage - 1) },
                enabled = currentPage > 0
            ) { Text("◀", color = Color.White) }
            Text("${currentPage + 1} / $pageCount", color = Color.White)
            IconButton(
                onClick = { if (currentPage < pageCount - 1) onPageChange(currentPage + 1) },
                enabled = currentPage < pageCount - 1
            ) { Text("▶", color = Color.White) }
        }
    }
}

@Composable
private fun EpubReaderContent(
    filePath: String,
    currentPage: Int,
    onPageChange: (Int) -> Unit,
    fontSize: Float,
    textColor: Color,
    bgColor: Color
) {
    val chapters = remember(filePath) {
        runCatching { EpubParser.parse(filePath) }.getOrDefault(emptyList())
    }
    val chapter = chapters.getOrNull(currentPage)

    Column(Modifier.fillMaxSize().background(bgColor)) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(vertical = 80.dp)
        ) {
            chapter?.let { ch ->
                item {
                    Text(
                        ch.title,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = textColor, fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                }
                items(ch.content) { block ->
                    EpubBlockView(block, fontSize, textColor)
                    Spacer(Modifier.height(8.dp))
                }
            } ?: item {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No content", color = textColor)
                }
            }
        }

        // Chapter navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgColor.copy(alpha = 0.95f))
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { if (currentPage > 0) onPageChange(currentPage - 1) },
                enabled = currentPage > 0
            ) { Text("← Prev", color = if (currentPage > 0) Primary else textColor.copy(alpha = 0.3f)) }
            Text(
                "${currentPage + 1} / ${chapters.size}",
                style = MaterialTheme.typography.labelLarge,
                color = textColor.copy(alpha = 0.6f)
            )
            TextButton(
                onClick = { if (currentPage < chapters.size - 1) onPageChange(currentPage + 1) },
                enabled = currentPage < chapters.size - 1
            ) { Text("Next →", color = if (currentPage < chapters.size - 1) Primary else textColor.copy(alpha = 0.3f)) }
        }
    }
}

@Composable
private fun EpubBlockView(block: EpubBlock, fontSize: Float, textColor: Color) {
    when (block) {
        is EpubBlock.Heading -> Text(
            block.text,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = (fontSize * (1.4f - (block.level - 1) * 0.1f)).sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            ),
            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
        )
        is EpubBlock.Paragraph -> Text(
            block.text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = fontSize.sp,
                color = textColor,
                lineHeight = (fontSize * 1.7f).sp
            )
        )
        is EpubBlock.Bold -> Text(
            buildAnnotatedString { withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(block.text) } },
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = fontSize.sp, color = textColor)
        )
        is EpubBlock.Italic -> Text(
            buildAnnotatedString { withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(block.text) } },
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = fontSize.sp, color = textColor)
        )
        is EpubBlock.Blank -> Spacer(Modifier.height((block.lines * 12).dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderTopBar(
    title: String,
    onBack: () -> Unit,
    onThemeToggle: () -> Unit,
    readerTheme: ReaderTheme,
    bgColor: Color,
    textColor: Color
) {
    TopAppBar(
        title = {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(color = textColor),
                maxLines = 1
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Text("←", style = MaterialTheme.typography.titleLarge.copy(color = textColor))
            }
        },
        actions = {
            TextButton(onClick = onThemeToggle) {
                Text(
                    when (readerTheme) {
                        ReaderTheme.DARK -> "🌙"
                        ReaderTheme.LIGHT -> "☀️"
                        ReaderTheme.SEPIA -> "📜"
                    },
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor.copy(alpha = 0.95f))
    )
}

@Composable
private fun ReaderBottomBar(
    fontSize: Float,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    bgColor: Color,
    textColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor.copy(alpha = 0.95f))
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Font Size:", style = MaterialTheme.typography.labelLarge.copy(color = textColor.copy(alpha = 0.7f)))
        Spacer(Modifier.width(12.dp))
        IconButton(onClick = onDecrease) {
            Text("A-", style = MaterialTheme.typography.titleMedium.copy(color = textColor))
        }
        Text(
            "${fontSize.toInt()}sp",
            style = MaterialTheme.typography.labelLarge.copy(color = textColor),
            modifier = Modifier.widthIn(min = 40.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        IconButton(onClick = onIncrease) {
            Text("A+", style = MaterialTheme.typography.titleMedium.copy(color = textColor))
        }
    }
}
