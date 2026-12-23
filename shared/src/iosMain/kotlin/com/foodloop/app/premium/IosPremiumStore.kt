package com.foodloop.app.premium

import platform.Foundation.NSUserDefaults

class IosPremiumStore : PremiumStore {

    private val defaults = NSUserDefaults.standardUserDefaults

    override fun isPremium(): Boolean = defaults.boolForKey(KEY_PREMIUM)

    override fun setPremium(enabled: Boolean) {
        defaults.setBool(enabled, forKey = KEY_PREMIUM)
    }

    private companion object {
        const val KEY_PREMIUM = "premium"
    }
}
