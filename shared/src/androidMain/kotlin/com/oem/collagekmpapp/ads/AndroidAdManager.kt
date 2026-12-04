package com.oem.collagekmpapp.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.firebase.remoteconfig.FirebaseRemoteConfig

/**
 * Android implementation of [AdManager].
 * Manages AdMob Interstitial ad lifecycle, preloading, frequency capping, and Remote Config gating.
 */
class AndroidAdManager(
    private val context: Context
) : AdManager {

    private var interstitialAd: InterstitialAd? = null
    private var lastAdShowTime: Long = 0L
    private var exportCount: Long = 0L

    // Google Official Test Interstitial Ad Unit ID
    private val testInterstitialAdUnitId = "ca-app-pub-3940256099942544/1033173712"

    override fun getRemoteConfig(): AdRemoteConfig {
        val frc = FirebaseRemoteConfig.getInstance()
        return AdRemoteConfig(
            adsEnabled = frc.getBoolean("ads_enabled"),
            bannerHomeEnabled = frc.getBoolean("banner_home_enabled"),
            bannerCreationsEnabled = frc.getBoolean("banner_creations_enabled"),
            bannerSettingsEnabled = frc.getBoolean("banner_settings_enabled"),
            bannerExportEnabled = frc.getBoolean("banner_export_enabled"),
            bannerEditorEnabled = frc.getBoolean("banner_editor_enabled"),
            interstitialEnabled = frc.getBoolean("interstitial_enabled"),
            interstitialCooldownSec = frc.getLong("interstitial_cooldown_sec"),
            interstitialExportInterval = frc.getLong("interstitial_export_interval"),
            appOpenAdEnabled = frc.getBoolean("app_open_ad_enabled"),
            rewardedAdEnabled = frc.getBoolean("rewarded_ad_enabled"),
            collapsibleBannerEnabled = frc.getBoolean("collapsible_banner_enabled"),
            umpConsentEnabled = frc.getBoolean("ump_consent_enabled"),
            bannerAdUnitId = frc.getString("banner_ad_unit_id"),
            interstitialAdUnitId = frc.getString("interstitial_ad_unit_id")
        )
    }

    override fun preloadInterstitial() {
        val config = getRemoteConfig()
        if (!config.adsEnabled || !config.interstitialEnabled) return

        val adUnitId = config.interstitialAdUnitId.ifBlank { testInterstitialAdUnitId }
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            context,
            adUnitId,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                }
            }
        )
    }

    override fun showInterstitial(onAdClosed: () -> Unit) {
        exportCount++
        val config = getRemoteConfig()

        // 1. Master Kill-Switch Check & Interstitial Specific Toggle
        if (!config.adsEnabled || !config.interstitialEnabled) {
            onAdClosed()
            return
        }

        // 2. Export Interval Check (e.g. show on every 2nd export)
        if (exportCount % config.interstitialExportInterval.coerceAtLeast(1L) != 0L) {
            onAdClosed()
            return
        }

        // 3. Cooldown Timer Check
        val now = System.currentTimeMillis()
        val elapsedSec = (now - lastAdShowTime) / 1000L
        if (elapsedSec < config.interstitialCooldownSec) {
            onAdClosed()
            return
        }

        val ad = interstitialAd
        val activity = context as? Activity

        if (ad != null && activity != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    lastAdShowTime = System.currentTimeMillis()
                    preloadInterstitial() // Preload next ad immediately
                    onAdClosed()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    interstitialAd = null
                    onAdClosed()
                }
            }
            ad.show(activity)
        } else {
            preloadInterstitial()
            onAdClosed()
        }
    }
}