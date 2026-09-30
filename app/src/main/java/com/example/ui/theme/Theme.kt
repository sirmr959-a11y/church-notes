package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val ChurchNotesDarkColorScheme = darkColorScheme(
    primary = GoldFoil,
    onPrimary = BibleBlackBackground,
    primaryContainer = GoldFoilDark,
    onPrimaryContainer = GoldFoilBright,
    secondary = GoldFoilBright,
    onSecondary = BibleBlackBackground,
    secondaryContainer = BibleLeatherCard,
    onSecondaryContainer = GoldFoilBright,
    tertiary = SacredEmerald,
    onTertiary = BibleBlackBackground,
    background = BibleBlackBackground,
    onBackground = WarmBibleWhite,
    surface = BibleLeatherSurface,
    onSurface = WarmBibleWhite,
    surfaceVariant = BibleLeatherCard,
    onSurfaceVariant = WarmBibleTextSecondary,
    outline = GoldBorder,
    outlineVariant = BibleLeatherBorder,
    error = RecordingRed,
    onError = BibleBlackBackground
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = ChurchNotesDarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = BibleBlackBackground.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = BibleBlackBackground.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
