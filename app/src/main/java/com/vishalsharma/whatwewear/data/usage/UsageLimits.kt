package com.vishalsharma.whatwewear.data.usage

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import javax.inject.Inject
import javax.inject.Singleton

// The numbers that decide how much one person can use the app.
// They live in Firebase Remote Config, so you can change them without a new app version.
// If Remote Config has not been reached yet, the defaults below are used.
data class Limits(
    val addPerWeek: Int,   // items a person can add in one 7-day window
    val aiPerWeek: Int,    // AI reads in one 7-day window
    val aiPerDay: Int,     // AI reads in one 24-hour window
    val totalCap: Int      // items in the whole wardrobe. 0 means no cap.
)

@Singleton
class UsageLimits @Inject constructor() {

    private val config: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance().also { rc ->
        rc.setConfigSettingsAsync(
            FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(3600)
                .build()
        )
        rc.setDefaultsAsync(
            mapOf<String, Any>(
                KEY_ADD_WEEK to DEFAULT_ADD_WEEK,
                KEY_AI_WEEK to DEFAULT_AI_WEEK,
                KEY_AI_DAY to DEFAULT_AI_DAY,
                KEY_TOTAL_CAP to DEFAULT_TOTAL_CAP
            )
        )
        rc.fetchAndActivate()
    }

    fun current(): Limits = Limits(
        addPerWeek = config.getLong(KEY_ADD_WEEK).toInt().coerceAtLeast(0),
        aiPerWeek = config.getLong(KEY_AI_WEEK).toInt().coerceAtLeast(0),
        aiPerDay = config.getLong(KEY_AI_DAY).toInt().coerceAtLeast(0),
        totalCap = config.getLong(KEY_TOTAL_CAP).toInt().coerceAtLeast(0)
    )

    companion object {
        // These are the names you create in Firebase Console > Remote Config
        const val KEY_ADD_WEEK = "add_limit_week"
        const val KEY_AI_WEEK = "ai_limit_week"
        const val KEY_AI_DAY = "ai_limit_day"
        const val KEY_TOTAL_CAP = "total_cap"

        // To test the limits quickly, lower these for one debug run (for example 3, 2, 2),
        // then put them back to 30, 25, 15 before you build the release.
        private const val DEFAULT_ADD_WEEK = 30L
        private const val DEFAULT_AI_WEEK = 25L
        private const val DEFAULT_AI_DAY = 15L
        private const val DEFAULT_TOTAL_CAP = 0L
    }
}