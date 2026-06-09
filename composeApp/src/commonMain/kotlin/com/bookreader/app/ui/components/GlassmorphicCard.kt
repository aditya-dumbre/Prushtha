package com.bookreader.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bookreader.app.ui.theme.GlassBorderDark
import com.bookreader.app.ui.theme.GlassOverlayDark

/**
 * Glassmorphic card component.
 *
 * On Android: relies on M3 surface + overlay tinting for a translucent look.
 * On Desktop: backdrop blur is NOT supported by Compose MP's Skia renderer.
 *             We simulate the frosted glass effect with a semi-transparent overlay
 *             (GlassOverlayDark) + a subtle border — intentional design decision, not a bug.
 */
@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f
    val overlayColor = if (isDark) GlassOverlayDark else Color(0x1A000000)
    val borderColor = if (isDark) GlassBorderDark else Color(0x1A000000)

    Box(
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = Color(0x40000000),
                spotColor = Color(0x40000000)
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        overlayColor,
                        overlayColor.copy(alpha = overlayColor.alpha * 0.6f)
                    )
                )
            )
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.75f))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(borderColor, borderColor.copy(alpha = 0.3f))
                ),
                shape = RoundedCornerShape(cornerRadius)
            ),
        content = content
    )
}
