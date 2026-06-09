package com.bookreader.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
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
import com.bookreader.app.ui.components.BookCoverCard
import com.bookreader.app.ui.theme.Primary
import com.bookreader.app.ui.theme.PrimaryVariant
import com.bookreader.app.ui.viewmodel.BookViewModel
import org.koin.compose.koinInject
import com.bookreader.app.platform.rememberFilePicker
import com.bookreader.app.platform.PlatformFile
import com.bookreader.app.ui.viewmodel.UploadState
import com.bookreader.app.ui.viewmodel.AuthViewModel
import com.bookreader.app.domain.models.AuthState
import com.bookreader.app.ui.screens.AuthScreen

class LibraryScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val bookViewModel: BookViewModel = koinInject()
        val authViewModel: AuthViewModel = koinInject()
        
        val books by bookViewModel.books.collectAsState()
        val authState by authViewModel.authState.collectAsState()
        
        var searchQuery by remember { mutableStateOf("") }
        var showSearch by remember { mutableStateOf(false) }

        val uploadState by bookViewModel.uploadState.collectAsState()
        var selectedFileForUpload by remember { mutableStateOf<PlatformFile?>(null) }
        var bookTitleInput by remember { mutableStateOf("") }
        var bookAuthorInput by remember { mutableStateOf("") }
        var showDetailsDialog by remember { mutableStateOf(false) }
        var uploadErrorMsg by remember { mutableStateOf<String?>(null) }

        val filePickerLauncher = rememberFilePicker(
            onFileSelected = { file ->
                if (file != null) {
                    selectedFileForUpload = file
                    bookTitleInput = file.name.substringBeforeLast('.')
                    bookAuthorInput = "Unknown"
                    showDetailsDialog = true
                    uploadErrorMsg = null
                    bookViewModel.resetUploadState()
                }
            },
            onError = { error ->
                uploadErrorMsg = error
            }
        )

        LaunchedEffect(uploadState) {
            if (uploadState is UploadState.Success) {
                showDetailsDialog = false
                selectedFileForUpload = null
                bookViewModel.resetUploadState()
            }
        }

        LaunchedEffect(authState) {
            if (authState is AuthState.LoggedOut) {
                navigator.replaceAll(AuthScreen())
            }
        }

        LaunchedEffect(Unit) { bookViewModel.loadBooks() }

        val filteredBooks = remember(books, searchQuery) {
            if (searchQuery.isBlank()) books
            else books.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.author.contains(searchQuery, ignoreCase = true)
            }
        }

        Scaffold(
            topBar = {
                LibraryTopBar(
                    showSearch = showSearch,
                    searchQuery = searchQuery,
                    onSearchToggle = { showSearch = !showSearch; if (!showSearch) searchQuery = "" },
                    onSearchChange = { searchQuery = it },
                    onRefreshClick = { bookViewModel.loadBooks() },
                    onSettingsClick = { navigator.push(SettingsScreen()) }
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { filePickerLauncher.launch() },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Add book") },
                    text = { Text("Add Book") },
                    containerColor = Primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            if (books.isEmpty()) {
                EmptyLibrary(modifier = Modifier.padding(padding))
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    contentPadding = PaddingValues(
                        start = 16.dp, end = 16.dp,
                        top = padding.calculateTopPadding() + 8.dp,
                        bottom = padding.calculateBottomPadding() + 80.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredBooks, key = { it.id }) { book ->
                        BookCoverCard(
                            book = book,
                            onClick = { navigator.push(BookDetailScreen(book)) }
                        )
                    }
                }
            }
        }

        if (showDetailsDialog && selectedFileForUpload != null) {
            AlertDialog(
                onDismissRequest = {
                    if (uploadState !is UploadState.Loading) {
                        showDetailsDialog = false
                        selectedFileForUpload = null
                        bookViewModel.resetUploadState()
                    }
                },
                title = { Text("Add Book Details") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val isLoading = uploadState is UploadState.Loading
                        
                        OutlinedTextField(
                            value = bookTitleInput,
                            onValueChange = { bookTitleInput = it },
                            label = { Text("Title") },
                            singleLine = true,
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        OutlinedTextField(
                            value = bookAuthorInput,
                            onValueChange = { bookAuthorInput = it },
                            label = { Text("Author") },
                            singleLine = true,
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        when (val state = uploadState) {
                            is UploadState.Loading -> {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Uploading... ${(state.progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                LinearProgressIndicator(
                                    progress = { state.progress },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            is UploadState.Error -> {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = state.message,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            else -> {}
                        }
                    }
                },
                confirmButton = {
                    val isLoading = uploadState is UploadState.Loading
                    Button(
                        onClick = {
                            val file = selectedFileForUpload
                            if (file != null) {
                                bookViewModel.addBook(bookTitleInput, bookAuthorInput, file)
                            }
                        },
                        enabled = !isLoading && bookTitleInput.isNotBlank()
                    ) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    val isLoading = uploadState is UploadState.Loading
                    if (!isLoading) {
                        TextButton(
                            onClick = {
                                showDetailsDialog = false
                                selectedFileForUpload = null
                                bookViewModel.resetUploadState()
                            }
                        ) {
                            Text("Cancel")
                        }
                    }
                }
            )
        }

        if (uploadErrorMsg != null) {
            AlertDialog(
                onDismissRequest = { uploadErrorMsg = null },
                title = { Text("Error Picking File") },
                text = { Text(uploadErrorMsg ?: "") },
                confirmButton = {
                    Button(onClick = { uploadErrorMsg = null }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LibraryTopBar(
    showSearch: Boolean,
    searchQuery: String,
    onSearchToggle: () -> Unit,
    onSearchChange: (String) -> Unit,
    onRefreshClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
                    )
                )
            )
    ) {
        TopAppBar(
            title = {
                AnimatedContent(targetState = showSearch, label = "search_toggle") { searching ->
                    if (searching) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text("Search books…") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else {
                        Column {
                            Text(
                                "My Library",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                "Your collection",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                )
                            )
                        }
                    }
                }
            },
            actions = {
                IconButton(onClick = onRefreshClick) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                }
                IconButton(onClick = onSearchToggle) {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0f)
            )
        )
    }
}

@Composable
private fun EmptyLibrary(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("📚", style = MaterialTheme.typography.displayLarge)
            Spacer(Modifier.height(16.dp))
            Text(
                "Your library is empty",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Tap + to add your first book",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            )
        }
    }
}
