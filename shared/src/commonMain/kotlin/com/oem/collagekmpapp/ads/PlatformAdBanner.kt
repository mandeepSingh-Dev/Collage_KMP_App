package com.oem.collagekmpapp.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

enum class AdPlacement {
    HOME,
    CREATIONS,
    SETTINGS,
    EXPORT,
    EDITOR
}

/**
 * Platform-agnostic composable for displaying an Ad banner.
 * Dynamically checks Remote Config for the specific placement.
 * On Android, renders [DismissableHomeBanner].
 * On iOS, acts as a no-op until Google Mobile Ads iOS SDK is integrated.
 */
@Composable
expect fun PlatformAdBanner(
    placement: AdPlacement = AdPlacement.HOME,
    isAdEnabledByConfig: Boolean = true,
    modifier: Modifier = Modifier
)
