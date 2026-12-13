package com.nookaraju.pennywise.data.security

import android.content.Context

class BiometricPreferences(
    context: Context,
    userId: String
) {

    private val preferences =
        context.applicationContext.getSharedPreferences(
            "pennywise_security_preferences",
            Context.MODE_PRIVATE
        )

    private val preferenceKey =
        "biometric_enabled_$userId"

    fun isEnabled(): Boolean {
        return preferences.getBoolean(
            preferenceKey,
            false
        )
    }

    fun setEnabled(enabled: Boolean) {
        preferences.edit()
            .putBoolean(preferenceKey, enabled)
            .apply()
    }
}