package com.example.growingtogether.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ─────────────────────────────
// ☀️ Default Light / Dark Themes
// ─────────────────────────────
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6750A4),
    onPrimary = Color.White,
    secondary = Color(0xFF625B71),
    onSecondary = Color.White,
    background = Color(0xFFFDF8FF),
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE6E0F8),
    onSurfaceVariant = Color(0xFF49454F),
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color.Black,
    secondary = Color(0xFFCCC2DC),
    onSecondary = Color.Black,
    background = Color(0xFF121212),
    onBackground = Color.White,
    surface = Color(0xFF1E1E1E),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = Color(0xFFE6E1E5),
    error = Color(0xFFCF6679),
    onError = Color.Black
)

// ─────────────────────────────
// 🌿 Mint Theme — Calm & Refreshing
// ─────────────────────────────
private val MintColorScheme = lightColorScheme(
    primary = Color(0xFF2F9E85),
    onPrimary = Color.White,
    secondary = Color(0xFF8ED1B2),
    onSecondary = Color.Black,
    background = Color(0xFFF3FFFB),
    onBackground = Color(0xFF002117),
    surface = Color(0xFFE0FAF0),
    onSurface = Color(0xFF003326),
    surfaceVariant = Color(0xFFC9F1E4),
    onSurfaceVariant = Color(0xFF004D39),
    error = Color(0xFFB3261E),
    onError = Color.White
)

// ─────────────────────────────
// 🌸 Pink Theme — Warm & Nurturing
// ─────────────────────────────
private val PinkColorScheme = lightColorScheme(
    primary = Color(0xFFE5739B),
    onPrimary = Color.White,
    secondary = Color(0xFFF9B6C3),
    onSecondary = Color.Black,
    background = Color(0xFFFFF7F9),
    onBackground = Color(0xFF3A0C18),
    surface = Color(0xFFFFE6EC),
    onSurface = Color(0xFF3A0C18),
    surfaceVariant = Color(0xFFF7CCD5),
    onSurfaceVariant = Color(0xFF5E1B2C),
    error = Color(0xFFB3261E),
    onError = Color.White
)

// ─────────────────────────────
// 💜 Lavender Theme — Soft & Gentle
// ─────────────────────────────
private val LavenderColorScheme = lightColorScheme(
    primary = Color(0xFF9575CD),
    onPrimary = Color.White,
    secondary = Color(0xFFD1C4E9),
    onSecondary = Color.Black,
    background = Color(0xFFF9F6FF),
    onBackground = Color(0xFF2B1B44),
    surface = Color(0xFFEDE3FF),
    onSurface = Color(0xFF2B1B44),
    surfaceVariant = Color(0xFFD8C7FF),
    onSurfaceVariant = Color(0xFF3F2C65),
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

// ─────────────────────────────
// 🌅 Sunrise Theme — Warm & Uplifting
// ─────────────────────────────
private val SunriseColorScheme = lightColorScheme(
    primary = Color(0xFFFFA726),
    onPrimary = Color.Black,
    secondary = Color(0xFFFFCC80),
    onSecondary = Color.Black,
    background = Color(0xFFFFF8E7),
    onBackground = Color(0xFF4B2E00),
    surface = Color(0xFFFFE6B3),
    onSurface = Color(0xFF4B2E00),
    surfaceVariant = Color(0xFFFFD580),
    onSurfaceVariant = Color(0xFF6B4000),
    error = Color(0xFFB3261E),
    onError = Color.White
)

// ─────────────────────────────
// 🪸 Coral Theme — Bright & Friendly
// ─────────────────────────────
private val CoralColorScheme = lightColorScheme(
    primary = Color(0xFFFF6F61),
    onPrimary = Color.White,
    secondary = Color(0xFFFFAB91),
    onSecondary = Color.Black,
    background = Color(0xFFFFF5F3),
    onBackground = Color(0xFF3B0A0B),
    surface = Color(0xFFFFE1DC),
    onSurface = Color(0xFF3B0A0B),
    surfaceVariant = Color(0xFFFFC8C2),
    onSurfaceVariant = Color(0xFF5E1C19),
    error = Color(0xFFB3261E),
    onError = Color.White
)

// ─────────────────────────────
// 🎨 Theme Enum
// ─────────────────────────────
enum class AppTheme {
    LIGHT,
    DARK,
    MINT,
    PINK,
    LAVENDER,
    SUNRISE,
    CORAL
}

// ─────────────────────────────
// 🌼 Theme Wrapper
// ─────────────────────────────
@Composable
fun GrowingTogetherTheme(
    theme: AppTheme = AppTheme.MINT, // default
    content: @Composable () -> Unit
) {
    val colorScheme = when (theme) {
        AppTheme.LIGHT -> LightColorScheme
        AppTheme.DARK -> DarkColorScheme
        AppTheme.MINT -> MintColorScheme
        AppTheme.PINK -> PinkColorScheme
        AppTheme.LAVENDER -> LavenderColorScheme
        AppTheme.SUNRISE -> SunriseColorScheme
        AppTheme.CORAL -> CoralColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
