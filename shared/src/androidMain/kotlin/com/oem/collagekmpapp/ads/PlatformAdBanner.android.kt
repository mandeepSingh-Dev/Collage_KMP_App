package com.oem.collagekmpapp.ads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.google.firebase.remoteconfig.FirebaseRemoteConfig

@Composable
actual fun PlatformAdBanner(
    placement: AdPlacement,
    isAdEnabledByConfig: Boolean,
    modifier: Modifier
) {
    var isEnabledRemote by remember { mutableStateOf(checkAdEnabled(placement)) }

    LaunchedEffect(placement) {
        try {
            val frc = FirebaseRemoteConfig.getInstance()
            frc.fetchAndActivate().addOnCompleteListener {
                isEnabledRemote = checkAdEnabled(placement)
            }
        } catch (_: Exception) {
            // Default to local check if Firebase Remote Config is initializing
        }
    }

    if (isAdEnabledByConfig && isEnabledRemote) {
        DismissableHomeBanner(
            isAdEnabledByConfig = true,
            modifier = modifier
        )
    }
}

private fun checkAdEnabled(placement: AdPlacement): Boolean {
    return try {
        val frc = FirebaseRemoteConfig.getInstance()
        val masterEnabled = frc.getBoolean("ads_enabled")
        if (!masterEnabled) return false

        when (placement) {
            AdPlacement.HOME -> frc.getBoolean("banner_home_enabled")
            AdPlacement.CREATIONS -> frc.getBoolean("banner_creations_enabled")
            AdPlacement.SETTINGS -> frc.getBoolean("banner_settings_enabled")
            AdPlacement.EXPORT -> frc.getBoolean("banner_export_enabled")
            AdPlacement.EDITOR -> frc.getBoolean("banner_editor_enabled")
        }
    } catch (_: Exception) {
        true
    }
}
