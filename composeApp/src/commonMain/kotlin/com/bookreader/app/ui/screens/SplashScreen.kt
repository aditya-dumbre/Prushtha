package com.bookreader.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.bookreader.app.domain.models.AuthState
import com.bookreader.app.ui.theme.BackgroundDark
import com.bookreader.app.ui.theme.Primary
import com.bookreader.app.ui.theme.PrimaryVariant
import com.bookreader.app.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import org.koin.compose.koinInject

class SplashScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val authViewModel: AuthViewModel = koinInject()
        val authState by authViewModel.authState.collectAsState()

        val scale by animateFloatAsState(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "splash_scale"
        )
        val alpha by animateFloatAsState(
            targetValue = 1f,
            animationSpec = tween(800, easing = EaseOutCubic),
            label = "splash_alpha"
        )

        LaunchedEffect(authState) {
            delay(1500)
            when (authState) {
                is AuthState.Authenticated -> navigator.replace(LibraryScreen())
                is AuthState.LoggedOut -> navigator.replace(AuthScreen())
                AuthState.Loading -> { /* wait */ }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(PrimaryVariant.copy(alpha = 0.4f), BackgroundDark),
                        radius = 900f
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .scale(scale)
                    .alpha(alpha)
            ) {
                Text(
                    text = "📖",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = androidx.compose.ui.unit.TextUnit(72f, androidx.compose.ui.unit.TextUnitType.Sp))
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "BookReader",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Your library, everywhere.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                )
            }
        }
    }
}
