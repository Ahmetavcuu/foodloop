package com.foodloop.app.premium

import android.content.Context

class AndroidPremiumStore(context: Context) : PremiumStore {

    private val prefs = context.getSharedPreferences("foodloop_settings", Context.MODE_PRIVATE)

    override fun isPremium(): Boolean = prefs.getBoolean(KEY_PREMIUM, false)

    override fun setPremium(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PREMIUM, enabled).apply()
    }

    private companion object {
        const val KEY_PREMIUM = "premium"
    }
}
