package com.oem.collagekmpapp.ads

import android.app.Activity
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

/**
 * Helper class for gathering user privacy consent in compliance with GDPR (EU/UK) and CCPA (California).
 * Executed prior to initializing Google Mobile Ads SDK.
 */
object UmpConsentManager {

    /**
     * Requests consent information update and displays the consent form if required by law.
     * @param activity Context required to present the privacy dialog.
     * @param onConsentGathered Callback invoked once consent status is confirmed or not required.
     */
    fun requestConsent(activity: Activity, onConsentGathered: () -> Unit) {
        val params = ConsentRequestParameters.Builder().build()
        val consentInformation = UserMessagingPlatform.getConsentInformation(activity)

        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    // Consent gathered or not required -> proceed to initialize Mobile Ads
                    onConsentGathered()
                }
            },
            { requestConsentError ->
                // Error fetching consent info -> proceed safely to initialization
                onConsentGathered()
            }
        )
    }
}