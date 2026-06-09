package com.bookreader.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.bookreader.app.domain.models.Book
import com.bookreader.app.domain.models.DownloadState
import com.bookreader.app.ui.theme.Primary
import com.bookreader.app.ui.theme.ProgressGreen
import com.bookreader.app.ui.theme.PrimaryVariant
import com.bookreader.app.ui.viewmodel.BookViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
data class BookDetailScreen(val book: Book) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val bookViewModel: BookViewModel = koinInject()
        val books by bookViewModel.books.collectAsState()
        val currentBook = books.find { it.id == book.id } ?: book
        val downloadStates by bookViewModel.downloadState.collectAsState()
        val downloadState = downloadStates[currentBook.id] ?: DownloadState.Idle
        val isDownloaded = currentBook.localFilePath != null

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            bookViewModel.deleteBook(currentBook.id)
                            navigator.pop()
                        }) {
                            Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0f)
                    )
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(padding)
            ) {
                // Hero cover
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    PrimaryVariant.copy(alpha = 0.8f),
                                    Primary.copy(alpha = 0.4f),
                                    MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(Primary.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentBook.title.take(2).uppercase(),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }

                Column(modifier = Modifier.padding(24.dp)) {
                    // File type chip
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (currentBook.fileType == "pdf")
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                        else Primary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = currentBook.fileType.uppercase(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (currentBook.fileType == "pdf")
                                    MaterialTheme.colorScheme.secondary
                                else Primary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = currentBook.title,
                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "by ${currentBook.author}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    )
                    Spacer(Modifier.height(24.dp))

                    // Progress
                    if (currentBook.progressPercent > 0.0) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Reading Progress", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "${currentBook.progressPercent.toInt()}%",
                                    style = MaterialTheme.typography.labelLarge.copy(color = ProgressGreen)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (currentBook.progressPercent / 100.0).toFloat() },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = ProgressGreen,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Spacer(Modifier.height(24.dp))
                        }
                    }

                    // Action buttons
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (!isDownloaded) {
                            Button(
                                onClick = { bookViewModel.downloadBook(currentBook.id) },
                                enabled = downloadState is DownloadState.Idle || downloadState is DownloadState.Error,
                                modifier = Modifier.weight(1f).height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                when (downloadState) {
                                    is DownloadState.Downloading -> {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("${downloadState.progressPercent.toInt()}%")
                                    }
                                    else -> Text("⬇ Download", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        Button(
                            onClick = { navigator.push(ReaderScreen(currentBook)) },
                            enabled = isDownloaded || downloadState is DownloadState.Done,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary)
                        ) {
                            Text("📖  Read", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
