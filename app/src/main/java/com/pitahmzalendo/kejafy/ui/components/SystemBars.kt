package com.pitahmzalendo.kejafy.ui.components

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Dark screens currently asking for white icons. Screens hand over to each
// other (feed → listing details → back), and the incoming screen's effect can
// run before the outgoing one's cleanup, so icon colour is derived from who's
// still asking rather than restored to some earlier value.
private val lightIconRequests = mutableSetOf<Any>()

/**
 * White status/navigation bar icons while a dark, edge-to-edge screen is
 * showing (and [enabled]); otherwise the theme's default icon colour.
 */
@Composable
fun LightSystemBarIcons(enabled: Boolean = true) {
    val view = LocalView.current
    val darkTheme = isSystemInDarkTheme()
    if (view.isInEditMode) return
    DisposableEffect(view, enabled, darkTheme) {
        val window = (view.context as? Activity)?.window ?: return@DisposableEffect onDispose {}
        val controller = WindowCompat.getInsetsController(window, view)
        fun apply() {
            val darkIcons = lightIconRequests.isEmpty() && !darkTheme
            controller.isAppearanceLightStatusBars = darkIcons
            controller.isAppearanceLightNavigationBars = darkIcons
        }
        val token = Any()
        if (enabled) lightIconRequests += token
        apply()
        onDispose {
            lightIconRequests -= token
            apply()
        }
    }
}
