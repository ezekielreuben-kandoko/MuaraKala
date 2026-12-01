package com.example.muarakala.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val MuaraKalaDarkColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = ObsidianBlack,
    primaryContainer = CharcoalGray,
    onPrimaryContainer = PureWhite,
    secondary = MutedSilver,
    onSecondary = ObsidianBlack,
    secondaryContainer = CharcoalGray,
    onSecondaryContainer = PureWhite,
    tertiary = PureWhite,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = CharcoalGray,
    onSurface = PureWhite,
    surfaceVariant = DeepAshSurface,
    onSurfaceVariant = MutedSilver,
    outline = BorderStrokeGray,
    outlineVariant = WaterLineSlate,
    error = DangerCrimson,
    onError = PureWhite
)

@Composable
fun MuaraKalaTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = ObsidianBlack.toArgb()
                window.navigationBarColor = ObsidianBlack.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = false
                insetsController.isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = MuaraKalaDarkColorScheme,
        typography = MuaraKalaTypography,
        content = content
    )
}
