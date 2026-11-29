package com.oem.collagekmpapp

import android.app.Activity
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Re-applies edge-to-edge whenever the APP theme flips (Settings / Home toggle), so status- and
 * navigation-bar icons stay light (white) on dark screens and dark (black) on light screens.
 */
@Composable
actual fun SyncStatusBarsTheme(isDark: Boolean) {
    val context = LocalContext.current
    val view = LocalView.current

    LaunchedEffect(isDark) {
        val activity = context as? ComponentActivity
        if (activity != null) {
            val style = if (isDark) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            }
            activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        }

        val window = (context as? Activity)?.window
        if (window != null) {
            val insetsController = WindowCompat.getInsetsController(window, view)
            // isAppearanceLightStatusBars = true -> dark/black icons (for light theme)
            // isAppearanceLightStatusBars = false -> light/white icons (for dark theme)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }
}

@Composable
fun SystemBarsThemeSync(activity: ComponentActivity) {
    SyncStatusBarsTheme(isDark = NeuColors.isDark)
}
