package com.oem.collagekmpapp.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
actual fun PlatformAdBanner(
    placement: AdPlacement,
    isAdEnabledByConfig: Boolean,
    modifier: Modifier
) {
    // iOS Ad Banner no-op until Google Mobile Ads iOS SDK is integrated
}
