package com.foodloop.app

import androidx.compose.ui.window.ComposeUIViewController
import com.foodloop.app.data.ProductRepository
import com.foodloop.app.premium.IosPremiumStore
import com.foodloop.app.reminder.IosReminderScheduler

private val scheduler by lazy { IosReminderScheduler().also { it.requestPermission() } }

private val repository by lazy {
    ProductRepository(
        dao = iosDatabase.productDao(),
        scheduler = scheduler,
        premiumStore = IosPremiumStore(),
    )
}

fun MainViewController() = ComposeUIViewController { App(repository) }
