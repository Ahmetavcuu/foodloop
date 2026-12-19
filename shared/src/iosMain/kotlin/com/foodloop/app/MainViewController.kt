package com.foodloop.app

import androidx.compose.ui.window.ComposeUIViewController
import com.foodloop.app.data.ProductRepository
import com.foodloop.app.reminder.IosReminderScheduler

private val scheduler by lazy { IosReminderScheduler().also { it.requestPermission() } }

private val repository by lazy { ProductRepository(iosDatabase.productDao(), scheduler) }

fun MainViewController() = ComposeUIViewController { App(repository) }
