package com.oem.collagekmpapp.ads

/**
 * Common interface for platform-specific ad operations.
 * Keeps commonMain code decoupled from platform SDKs (AdMob / Google Mobile Ads).
 */
interface AdManager {
    /** Reads active ad configuration from Firebase Remote Config. */
    fun getRemoteConfig(): AdRemoteConfig

    /** Preloads an Interstitial Ad in the background so it shows instantly when requested. */
    fun preloadInterstitial()

    /**
     * Attempts to show an Interstitial Ad upon completing an export milestone.
     * Evaluates ads_enabled, cooldown timer, and export counter before showing.
     * @param onAdClosed Callback invoked when the ad closes, fails, or is bypassed by config.
     */
    fun showInterstitial(onAdClosed: () -> Unit)
}