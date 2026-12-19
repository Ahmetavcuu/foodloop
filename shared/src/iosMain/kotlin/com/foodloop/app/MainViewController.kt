package com.foodloop.app

import androidx.compose.ui.window.ComposeUIViewController
import com.foodloop.app.data.ProductRepository

private val repository by lazy { ProductRepository(iosDatabase.productDao()) }

fun MainViewController() = ComposeUIViewController { App(repository) }
