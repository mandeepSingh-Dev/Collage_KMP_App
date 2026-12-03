package com.oem.collagekmpapp.ads

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Dismissable HomeScreen Mini Banner.
 * Renders a compact AdView banner with an explicit (X) close button on the top-right.
 * Tapping (X) dismisses the banner for the current app session.
 */
@Composable
fun DismissableHomeBanner(
    isAdEnabledByConfig: Boolean = true,
    modifier: Modifier = Modifier
) {
    var isDismissed by remember { mutableStateOf(false) }

    // If disabled by Remote Config or dismissed by user -> do not render
    if (isAdEnabledByConfig && !isDismissed) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // AdMob Adaptive Banner View
            AdBannerView(modifier = Modifier.align(Alignment.Center))

            // Small (X) close button positioned safely outside the ad content frame
            IconButton(
                onClick = { isDismissed = true },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss Ad",
                    tint = Color.Gray
                )
            }
        }
    }
}