package com.bookreader.app.platform

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
actual fun rememberFilePicker(
    onFileSelected: (PlatformFile?) -> Unit,
    onError: (String) -> Unit
): FilePickerLauncher {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) {
            onFileSelected(null)
            return@rememberLauncherForActivityResult
        }
        scope.launch(Dispatchers.Default) {
            try {
                val contentResolver = context.contentResolver
                var name = "unknown_book"
                var sizeBytes = 0L
                val cursor = contentResolver.query(uri, null, null, null, null)
                cursor?.use { c ->
                    if (c.moveToFirst()) {
                        val nameIndex = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1) {
                            name = c.getString(nameIndex)
                        }
                        val sizeIndex = c.getColumnIndex(OpenableColumns.SIZE)
                        if (sizeIndex != -1) {
                            sizeBytes = c.getLong(sizeIndex)
                        }
                    }
                }
                val fileType = name.substringAfterLast('.', "").lowercase()
                if (fileType != "pdf" && fileType != "epub") {
                    onError("Unsupported file type: $fileType")
                    return@launch
                }
                if (sizeBytes > 50 * 1024 * 1024) {
                    onError("File too large (max 50MB)")
                    return@launch
                }
                val bytes = withContext(Dispatchers.IO) {
                    contentResolver.openInputStream(uri)?.use { it.readBytes() }
                }
                if (bytes != null) {
                    onFileSelected(PlatformFile(name, sizeBytes, fileType, bytes))
                } else {
                    onError("Failed to read file contents")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onError("Failed to select file: ${e.message}")
            }
        }
    }
    return remember(launcher) {
        FilePickerLauncher {
            launcher.launch(
                arrayOf(
                    "application/pdf",
                    "application/epub+zip",
                    "application/x-epub+zip"
                )
            )
        }
    }
}

actual class FilePickerLauncher(private val onLaunch: () -> Unit) {
    actual fun launch() {
        onLaunch()
    }
}
