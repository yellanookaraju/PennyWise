package com.nookaraju.pennywise.data.sync

import android.content.Context

class CloudSyncPreferences(
    context: Context,
    private val userId: String
) {

    private val preferences =
        context.applicationContext.getSharedPreferences(
            "pennywise_cloud_preferences",
            Context.MODE_PRIVATE
        )

    private val preferenceKey = "cloud_sync_$userId"

    fun isEnabled(): Boolean =
        preferences.getBoolean(preferenceKey, false)

    fun setEnabled(enabled: Boolean) {
        preferences.edit()
            .putBoolean(preferenceKey, enabled)
            .apply()
    }
}
