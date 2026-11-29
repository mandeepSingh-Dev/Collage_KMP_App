package com.oem.collagekmpapp.firebase

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings

actual class RemoteConfigManager(private val context: Context) {
    private val remoteConfig by lazy {
        FirebaseRemoteConfig.getInstance().apply {
            val configSettings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(0) // Instant fetch for immediate testing / development
                .build()
            setConfigSettingsAsync(configSettings)
            setDefaultsAsync(
                mapOf(
                    "min_required_version_code" to 1L,
                    "latest_version_code" to 1L,
                    "latest_version_name" to "1.0",
                    "force_update_message" to "A new update is available. Please update Collage Studio to continue.",
                    "update_url" to "https://play.google.com/store/apps/details?id=com.oem.collagekmpapp",
                    "optional_update_open_interval" to 5L
                )
            )
        }
    }

    actual fun fetchAndCheckUpdate(currentVersionCode: Int, onResult: (UpdateInfo) -> Unit) {
        try {
            val appVersionCode = if (currentVersionCode > 0) currentVersionCode else getAppVersionCode()
            remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
                val minRequiredCode = remoteConfig.getLong("min_required_version_code").toInt()
                val latestVersionCode = remoteConfig.getLong("latest_version_code").toInt()
                val latestVersion = remoteConfig.getString("latest_version_name")
                val message = remoteConfig.getString("force_update_message")
                val url = remoteConfig.getString("update_url")
                val openInterval = remoteConfig.getLong("optional_update_open_interval").toInt().coerceAtLeast(1)

                val force = appVersionCode < minRequiredCode
                val optional = !force && (appVersionCode < latestVersionCode)
                android.util.Log.d(
                    "RemoteConfig",
                    "Fetch complete (success=${task.isSuccessful}) -> App Code: $appVersionCode | Min Required: $minRequiredCode | Latest Code: $latestVersionCode | Force: $force | Optional: $optional | Interval: $openInterval"
                )
                onResult(
                    UpdateInfo(
                        forceUpdate = force,
                        optionalUpdate = optional,
                        latestVersion = latestVersion,
                        updateUrl = url,
                        updateMessage = message,
                        optionalUpdateOpenInterval = openInterval
                    )
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("RemoteConfig", "Fetch failed", e)
            onResult(UpdateInfo())
        }
    }

    private fun getAppVersionCode(): Int {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                pInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode
            }
        } catch (_: Exception) {
            1
        }
    }
}

@Composable
actual fun rememberRemoteConfig(): RemoteConfigManager {
    val context = LocalContext.current
    return remember(context) { RemoteConfigManager(context) }
}
