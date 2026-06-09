package com.bookreader.app.platform

import androidx.compose.runtime.Composable

class PlatformFile(
    val name: String,
    val sizeBytes: Long,
    val fileType: String,
    val bytes: ByteArray
)

@Composable
expect fun rememberFilePicker(
    onFileSelected: (PlatformFile?) -> Unit,
    onError: (String) -> Unit
): FilePickerLauncher

expect class FilePickerLauncher {
    fun launch()
}
