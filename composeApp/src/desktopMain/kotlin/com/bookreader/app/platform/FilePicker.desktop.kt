package com.bookreader.app.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import javax.swing.SwingUtilities

@Composable
actual fun rememberFilePicker(
    onFileSelected: (PlatformFile?) -> Unit,
    onError: (String) -> Unit
): FilePickerLauncher {
    val scope = rememberCoroutineScope()
    return remember {
        FilePickerLauncher {
            scope.launch(Dispatchers.Default) {
                try {
                    var selectedFile: File? = null
                    SwingUtilities.invokeAndWait {
                        val dialog = FileDialog(null as Frame?, "Select Book", FileDialog.LOAD)
                        dialog.setFilenameFilter { _, name ->
                            name.endsWith(".pdf", ignoreCase = true) || name.endsWith(".epub", ignoreCase = true)
                        }
                        dialog.file = "*.pdf;*.epub"
                        dialog.isVisible = true
                        val file = dialog.file
                        val dir = dialog.directory
                        if (file != null && dir != null) {
                            selectedFile = File(dir, file)
                        }
                    }
                    val file = selectedFile
                    if (file != null) {
                        val name = file.name
                        val sizeBytes = file.length()
                        val fileType = file.extension.lowercase()
                        if (fileType != "pdf" && fileType != "epub") {
                            onError("Unsupported file type: $fileType")
                            return@launch
                        }
                        if (sizeBytes > 50 * 1024 * 1024) {
                            onError("File too large (max 50MB)")
                            return@launch
                        }
                        val bytes = withContext(Dispatchers.IO) {
                            file.readBytes()
                        }
                        onFileSelected(PlatformFile(name, sizeBytes, fileType, bytes))
                    } else {
                        onFileSelected(null)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    onError("Failed to select file: ${e.message}")
                }
            }
        }
    }
}

actual class FilePickerLauncher(private val onLaunch: () -> Unit) {
    actual fun launch() {
        onLaunch()
    }
}
