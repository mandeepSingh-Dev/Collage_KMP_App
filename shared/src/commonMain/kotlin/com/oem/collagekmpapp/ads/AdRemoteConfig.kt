package com.oem.collagekmpapp.ads

/**
 * Data class representing remote ad configuration fetched from Firebase Remote Config.
 * Allows dynamic control over ad visibility, placement toggles, frequency capping, and kill-switches.
 */
data class AdRemoteConfig(
    /** Master kill-switch: true = ads enabled, false = all ads suppressed app-wide. */
    val adsEnabled: Boolean = true,
    
    /** Controls dismissable mini banner ad visibility on HomeScreen. */
    val bannerHomeEnabled: Boolean = true,

    /** Controls banner ad visibility on My Creations screen. */
    val bannerCreationsEnabled: Boolean = true,

    /** Controls banner ad visibility on Settings screen. */
    val bannerSettingsEnabled: Boolean = true,

    /** Controls banner ad visibility on Export screen below 'Save to Gallery'. */
    val bannerExportEnabled: Boolean = true,
    
    /** Controls banner ad visibility inside active editor screens. */
    val bannerEditorEnabled: Boolean = false,
    
    /** Minimum cooldown period in seconds required between full-screen Interstitial Ads. */
    val interstitialCooldownSec: Long = 120L,
    
    /** Export frequency count required before triggering an Interstitial Ad (e.g. 2 = every 2nd export). */
    val interstitialExportInterval: Long = 2L,

    /** Specific toggle for full-screen Interstitial Ads. */
    val interstitialEnabled: Boolean = true,

    /** Controls App Open Ads on launch/resume. */
    val appOpenAdEnabled: Boolean = false,

    /** Controls Rewarded Video Ads for reward milestones. */
    val rewardedAdEnabled: Boolean = false,

    /** Controls AdMob Collapsible Banner Ads. */
    val collapsibleBannerEnabled: Boolean = false,

    /** Toggles User Messaging Platform (UMP) GDPR/CCPA privacy consent dialog. */
    val umpConsentEnabled: Boolean = true,

    /** Dynamic AdMob Banner Ad Unit ID override from Remote Config. */
    val bannerAdUnitId: String = "",

    /** Dynamic AdMob Interstitial Ad Unit ID override from Remote Config. */
    val interstitialAdUnitId: String = ""
)