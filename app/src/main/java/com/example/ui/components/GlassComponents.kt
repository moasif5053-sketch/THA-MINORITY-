package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MemoryIndigo
import com.example.ui.theme.MemoryViolet
import com.example.ui.theme.SunGold
import com.example.ui.theme.VoiceCoral
import com.example.ui.theme.WarmPeach

/**
 * Full-screen dreamy aurora mesh backdrop so frosted glass cards glow naturally across every screen.
 * Blurs ONLY the background orbs layer (never text/content), keeping UI razor-sharp on all API levels.
 */
@Composable
fun AuroraGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = isSystemInDarkTheme()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isDark) {
                    Brush.verticalGradient(
                        listOf(Color(0xFF150E2D), Color(0xFF1B123A), Color(0xFF120B26))
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(Color(0xFFEEE8FF), Color(0xFFF6F1FF), Color(0xFFFFF1ED))
                    )
                }
            ),
    ) {
        val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.blur(46.dp)
        } else {
            Modifier
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(blurMod),
        ) {
            // Top-left violet glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MemoryViolet.copy(alpha = if (isDark) 0.42f else 0.30f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.14f, size.height * 0.12f),
                    radius = size.width * 0.65f,
                ),
                center = Offset(size.width * 0.14f, size.height * 0.12f),
                radius = size.width * 0.65f,
            )
            // Top-right coral-peach glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        VoiceCoral.copy(alpha = if (isDark) 0.34f else 0.28f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.90f, size.height * 0.22f),
                    radius = size.width * 0.56f,
                ),
                center = Offset(size.width * 0.90f, size.height * 0.22f),
                radius = size.width * 0.56f,
            )
            // Middle-left warm gold highlight
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SunGold.copy(alpha = if (isDark) 0.16f else 0.22f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.08f, size.height * 0.58f),
                    radius = size.width * 0.52f,
                ),
                center = Offset(size.width * 0.08f, size.height * 0.58f),
                radius = size.width * 0.52f,
            )
            // Bottom-right soft violet aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isDark) Color(0xFF7B52FF) else WarmPeach).copy(alpha = if (isDark) 0.32f else 0.36f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.82f),
                    radius = size.width * 0.68f,
                ),
                center = Offset(size.width * 0.85f, size.height * 0.82f),
                radius = size.width * 0.68f,
            )
        }

        content()
    }
}

/**
 * Translucent frosted glass panel with glossy diagonal fill, specular rim highlight border, and soft glow.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color? = null,
    elevation: Dp = 8.dp,
    strong: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = isSystemInDarkTheme()

    val fillBrush = when {
        tintColor != null -> Brush.linearGradient(
            colors = listOf(
                tintColor.copy(alpha = if (isDark) 0.42f else 0.72f),
                tintColor.copy(alpha = if (isDark) 0.22f else 0.46f),
            )
        )
        isDark -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (strong) 0.20f else 0.14f),
                Color.White.copy(alpha = if (strong) 0.09f else 0.05f),
            )
        )
        else -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (strong) 0.86f else 0.72f),
                Color.White.copy(alpha = if (strong) 0.60f else 0.44f),
            )
        )
    }

    val rimBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.36f),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.20f),
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.96f),
                Color.White.copy(alpha = 0.32f),
                Color.White.copy(alpha = 0.78f),
            )
        )
    }

    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = MemoryViolet.copy(alpha = if (isDark) 0.35f else 0.12f),
                spotColor = MemoryIndigo.copy(alpha = if (isDark) 0.45f else 0.16f),
            )
            .clip(shape)
            .background(fillBrush)
            .border(BorderStroke(1.2.dp, rimBrush), shape)
            .then(clickMod),
        content = content,
    )
}

/**
 * Glossy translucent pill meant for dark/violet headers or subtle badges.
 */
@Composable
fun GlassHeaderPill(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(50),
    content: @Composable BoxScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = Color.White.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.34f)),
    ) {
        Box(content = content)
    }
}
