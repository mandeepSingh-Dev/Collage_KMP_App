# Google Mobile Ads (AdMob) & UMP Consent Documentation

This document provides a complete guide on how Ads and GDPR/CCPA Privacy Consent are implemented, configured via Firebase Remote Config, and tested in **Collage Studio (KMP App)**.

---

## 1. Overview & Architecture

The app uses **Google Mobile Ads SDK** (AdMob) and **User Messaging Platform (UMP) SDK** for Kotlin Multiplatform (KMP).

* **Common Interface / Decoupling:** `shared/src/commonMain/kotlin/com/oem/collagekmpapp/ads/`
  * `AdManager.kt`: Interface for preloading and showing interstitial ads.
  * `AdRemoteConfig.kt`: Data model for Remote Config parameters.
  * `PlatformAdBanner.kt`: Cross-platform `@Composable` expect declaration.
* **Android Implementation:** `shared/src/androidMain/kotlin/com/oem/collagekmpapp/ads/`
  * `UmpConsentManager.kt`: Requests user consent (GDPR / CCPA) prior to SDK initialization.
  * `AndroidAdManager.kt`: Manages interstitial ad preloading, cooldown timers, and export counters.
  * `AdBannerView.kt`: Compose wrapper for adaptive `AdView` banners.
  * `DismissableHomeBanner.kt`: Adaptive banner with a top-right `(X)` close button for session dismissal.
  * `PlatformAdBanner.android.kt`: Android actual implementation for cross-platform screens.
* **iOS Implementation:** `shared/src/iosMain/kotlin/com/oem/collagekmpapp/ads/PlatformAdBanner.ios.kt` (no-op until iOS Google Mobile Ads SDK is integrated).

---

## 2. Ad Placements in App

| Screen | Ad Type | Component | Remote Config Key |
| :--- | :--- | :--- | :--- |
| **Home Screen** | Adaptive Banner (Dismissable) | `DismissableHomeBanner` | `banner_home_enabled` |
| **My Creations Screen** | Adaptive Banner (Dismissable) | `PlatformAdBanner` | `banner_creations_enabled` |
| **Settings Screen** | Adaptive Banner (Dismissable) | `PlatformAdBanner` | `banner_settings_enabled` |
| **Export & Share Screen** | Adaptive Banner | `PlatformAdBanner` | `banner_export_enabled` |
| **Editor Canvas Screens** | Banner (Optional / Disabled by default) | — | `banner_editor_enabled` |
| **Export Complete Milestone** | Full-Screen Interstitial | `AndroidAdManager.showInterstitial()` | `interstitial_cooldown_sec`, `interstitial_export_interval` |

---

## 3. Firebase Remote Config Fields Reference

All ads are dynamically controlled in real-time via Firebase Remote Config without needing an app update.

| Parameter Key | Type | Default Value | Description |
| :--- | :--- | :--- | :--- |
| `ads_enabled` | `Boolean` | `true` | **Master Kill-Switch:** `true` = ads enabled app-wide; `false` = suppresses all ads immediately. |
| `banner_home_enabled` | `Boolean` | `true` | Toggles dismissable banner on the Home Screen. |
| `banner_creations_enabled` | `Boolean` | `true` | Toggles dismissable banner on the My Creations Screen. |
| `banner_settings_enabled` | `Boolean` | `true` | Toggles dismissable banner on the Settings Screen. |
| `banner_export_enabled` | `Boolean` | `true` | Toggles banner on the Export & Share Screen below action buttons. |
| `banner_editor_enabled` | `Boolean` | `false` | Toggles banner inside active editor canvases (disabled by default to preserve editing space). |
| `interstitial_enabled` | `Boolean` | `true` | Specific toggle for full-screen Interstitial ads. |
| `interstitial_cooldown_sec` | `Long` | `120` | Minimum cooldown period in seconds required between full-screen Interstitial ads (e.g. 120s = 2 min). |
| `interstitial_export_interval` | `Long` | `2` | Export frequency count before triggering an Interstitial ad (e.g. `2` = show on every 2nd export). |
| `app_open_ad_enabled` | `Boolean` | `false` | Toggles App Open Ads on cold start / app resume. |
| `rewarded_ad_enabled` | `Boolean` | `false` | Toggles Rewarded Video Ads for reward milestones. |
| `collapsible_banner_enabled` | `Boolean` | `false` | Toggles AdMob Collapsible Banner Ads. |
| `ump_consent_enabled` | `Boolean` | `true` | Toggles User Messaging Platform (UMP) GDPR/CCPA privacy consent dialog. |
| `banner_ad_unit_id` | `String` | `""` | Dynamic AdMob Banner Ad Unit ID override from Remote Config. |
| `interstitial_ad_unit_id` | `String` | `""` | Dynamic AdMob Interstitial Ad Unit ID override from Remote Config. |

---

## 4. App ID & Ad Unit IDs Configuration

### App ID (`AndroidManifest.xml`)
Configured under `<meta-data>` tag in `androidApp/src/main/AndroidManifest.xml`:
```xml
<meta-data
    android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="ca-app-pub-1102281411504048~5112349460" />
```

### Official Google Test Ad Unit IDs (Used in Code During Development)
To prevent invalid click penalties on your AdMob account, test Ad Unit IDs are used in code during development:

* **Test Banner Ad Unit ID:** `ca-app-pub-3940256099942544/6300978111` (in `AdBannerView.kt`)
* **Test Interstitial Ad Unit ID:** `ca-app-pub-3940256099942544/1033173712` (in `AndroidAdManager.kt`)

> **Note:** Before releasing to production on the Google Play Store, create production Ad Unit IDs in your AdMob Console under App ID `ca-app-pub-1102281411504048~5112349460` and replace the test IDs.

---

## 5. How Testing Should Be Done

### Step A: Verify Logcat for Test Device Registration
1. Connect an Android test device or emulator.
2. Launch the app (`androidApp`).
3. Open **Logcat** in Android Studio (Ensure filter is set to **No Filters**).
4. Filter/search for `setTestDeviceIds` or `tag:Ads`.
5. You will see an `Info` log line from the SDK:
   ```text
   I/Ads: Use RequestConfiguration.Builder().setTestDeviceIds(Arrays.asList("F51A664D7D689E09052DAB6DE4D918A8")) to get test ads on this device.
   ```

### Step B: Register Test Device in AdMob Console
1. Go to [AdMob Console](https://admob.google.com/) -> **Settings** -> **Test devices**.
2. Click **Add test device**.
3. Select **Android** and paste your device ID (e.g., `F51A664D7D689E09052DAB6DE4D918A8`).
4. Click **Save**.

### Step C: Testing Banners & Dismissal
1. Open **Home Screen**, **My Creations**, **Settings**, or **Export & Share** screens.
2. A test banner with the label **"Nice job! This is a 320x50 test ad"** will display at the bottom.
3. Tap the **`(X)`** close button on Home / Creations / Settings banners to verify session dismissal.

### Step D: Testing Interstitials on Export
1. Edit any photo or collage and tap **Export**.
2. Complete the export.
3. The first export increments the counter. On the 2nd export (matching `interstitial_export_interval = 2`), a full-screen test Interstitial ad will display.
4. Closing the ad resumes the app flow seamlessly.

---

## 6. UMP Privacy Consent (GDPR / CCPA)

* Handled automatically on app cold start inside `MainActivity.onCreate`:
  ```kotlin
  UmpConsentManager.requestConsent(this) {
      MobileAds.initialize(this)
  }
  ```
* For users in EEA/UK or California, a native privacy consent dialog is presented automatically before any ad requests are initialized.
