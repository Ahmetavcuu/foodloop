package com.foodloop.app.premium

const val FREE_PRODUCT_LIMIT = 20

interface PremiumStore {
    fun isPremium(): Boolean
    fun setPremium(enabled: Boolean)
}

data class PremiumFeature(val emoji: String, val title: String, val description: String)

val PREMIUM_FEATURES = listOf(
    PremiumFeature("📷", "Fotoğraftan SKT okuma", "Paketin fotoğrafını çek, son kullanma tarihi otomatik dolsun"),
    PremiumFeature("🛒", "Alışveriş listesi önerisi", "Tüketim alışkanlıklarına göre ne alacağını, neyi az alacağını söyler"),
    PremiumFeature("⏰", "2 saatte bir hatırlatma", "Son iki gün boyunca 09:00-21:00 arasında 2 saatte bir bildirim"),
    PremiumFeature("♾️", "Sınırsız ürün", "Ücretsiz sürümde en fazla $FREE_PRODUCT_LIMIT ürün eklenebilir"),
)
