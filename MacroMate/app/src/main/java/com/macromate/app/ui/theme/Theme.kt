package com.macromate.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = AccentBlue,
    onPrimary = TextOnDark,
    primaryContainer = AccentBlue.copy(alpha = 0.2f),
    onPrimaryContainer = AccentBlueDark,
    secondary = ToolbarDark,
    onSecondary = TextOnDark,
    secondaryContainer = ToolbarDark.copy(alpha = 0.1f),
    onSecondaryContainer = ToolbarDark,
    tertiary = PositiveGreen,
    onTertiary = TextOnDark,
    tertiaryContainer = PositiveGreen.copy(alpha = 0.2f),
    onTertiaryContainer = PositiveGreen,
    error = NegativeRed,
    onError = TextOnDark,
    errorContainer = NegativeRed.copy(alpha = 0.2f),
    onErrorContainer = NegativeRed,
    background = BackgroundWhite,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = DividerGray,
    onSurfaceVariant = TextSecondary,
    outline = DividerGray,
    outlineVariant = CardBorder
)

@Composable
fun MacroMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current
    
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = ToolbarDark.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}