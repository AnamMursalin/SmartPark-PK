package com.example.smartpark.data

import android.content.Context

/**
 * Lightweight persistence wrapper. The prototype keeps state in-memory, but this
 * gives a single place to persist things like wallet balance or onboarding state.
 */
class LocalPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("smartpark_prefs", Context.MODE_PRIVATE)

    var onboardingComplete: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING, false)
        set(value) { prefs.edit().putBoolean(KEY_ONBOARDING, value).apply() }

    var walletBalance: Int
        get() = prefs.getInt(KEY_WALLET, 1250)
        set(value) { prefs.edit().putInt(KEY_WALLET, value).apply() }

    companion object {
        private const val KEY_ONBOARDING = "onboarding_complete"
        private const val KEY_WALLET = "wallet_balance"
    }
}
