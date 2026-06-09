package com.bookreader.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.bookreader.app.di.commonModule
import com.bookreader.app.di.desktopModule
import org.koin.core.context.startKoin
import org.koin.core.parameter.parametersOf

fun main() = application {
    startKoin {
        properties(mapOf("baseUrl" to "http://localhost:8080"))
        modules(desktopModule, commonModule)
    }
    Window(
        onCloseRequest = ::exitApplication,
        title = "BookReader"
    ) {
        App()
    }
}
