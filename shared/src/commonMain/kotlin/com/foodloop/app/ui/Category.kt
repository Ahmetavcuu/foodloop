package com.foodloop.app.ui

fun categoryEmoji(category: String): String = when (category) {
    "Süt Ürünleri" -> "🥛"
    "Et-Tavuk" -> "🍗"
    "Sebze-Meyve" -> "🥦"
    "Fırın" -> "🍞"
    "İçecek" -> "🧃"
    "Kuru Gıda" -> "🌾"
    else -> "🍽️"
}
