package com.foodloop.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDate

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val quantity: Int,
    val purchaseDate: String,
    val expiryDate: String,
    val status: String = ProductStatus.ACTIVE.name,
    val closedDate: String? = null,
    val wasteReason: String? = null,
) {
    val expiry: LocalDate get() = LocalDate.parse(expiryDate)
}

enum class ProductStatus { ACTIVE, CONSUMED, WASTED }

enum class WasteReason(val label: String) {
    FAZLA_ALDIM("Fazla aldım"),
    UNUTTUM("Unuttum"),
    BOZULDU("Bozuldu"),
    BEGENMEDIM("Beğenmedim"),
    TARIHI_GECTI("Tarihi geçti"),
}

val CATEGORIES = listOf("Süt Ürünleri", "Et-Tavuk", "Sebze-Meyve", "Fırın", "İçecek", "Kuru Gıda", "Diğer")
