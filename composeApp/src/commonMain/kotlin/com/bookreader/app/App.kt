package com.bookreader.app

import androidx.compose.runtime.*
import cafe.adriel.voyager.navigator.Navigator
import com.bookreader.app.ui.screens.SplashScreen
import com.bookreader.app.ui.theme.AppTheme
import com.bookreader.app.ui.theme.BookReaderTheme
import com.bookreader.app.ui.theme.LocalAppTheme

@Composable
fun App() {
    var appTheme by remember { mutableStateOf(AppTheme.DARK) }

    CompositionLocalProvider(LocalAppTheme provides appTheme) {
        BookReaderTheme(appTheme = appTheme) {
            Navigator(SplashScreen())
        }
    }
}
