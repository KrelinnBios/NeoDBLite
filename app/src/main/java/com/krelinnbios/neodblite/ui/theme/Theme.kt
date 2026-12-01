package com.krelinnbios.neodblite.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val appCorner = RoundedCornerShape(8.dp)

private val appShapes = Shapes(
    extraSmall = appCorner,
    small = appCorner,
    medium = appCorner,
    large = appCorner,
    extraLarge = appCorner
)

@Composable
fun NeoDBLiteTheme(
    appTheme: AppThemeSettings = AppThemeSettings(),
    content: @Composable () -> Unit
) {
    val isDark = appTheme.mode.isDark(isSystemInDarkTheme())
    val colorScheme = appTheme.color.scheme(isDark)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.surfaceContainer.toArgb()
            window.navigationBarColor = colorScheme.surfaceContainer.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = NeoDBTypography,
        shapes = appShapes,
        content = content
    )
}
