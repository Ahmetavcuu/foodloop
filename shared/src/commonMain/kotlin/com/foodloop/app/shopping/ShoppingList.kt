package com.foodloop.app.shopping

import com.foodloop.app.data.Product
import com.foodloop.app.data.ProductStatus
import com.foodloop.app.data.WasteReason
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus

enum class ShoppingAction { BUY, BUY_LESS, SKIP }

data class ShoppingItem(
    val name: String,
    val category: String,
    val quantity: Int,
    val action: ShoppingAction,
    val reason: String,
)

private const val LOOKBACK_DAYS = 30

fun buildShoppingList(products: List<Product>, today: LocalDate): List<ShoppingItem> {
    val since = today.minus(LOOKBACK_DAYS, DateTimeUnit.DAY)

    val recent = products.filter { p ->
        val closed = p.closedDate?.let { LocalDate.parse(it) }
        closed != null && closed >= since && closed <= today
    }
    val active = products.filter { it.status == ProductStatus.ACTIVE.name }

    val names = (recent + active).map { it.name.trim().lowercase() }.distinct()

    return names.mapNotNull { key ->
        val history = recent.filter { it.name.trim().lowercase() == key }
        val inStock = active.filter { it.name.trim().lowercase() == key }
        val sample = (history + inStock).first()

        val consumed = history.filter { it.status == ProductStatus.CONSUMED.name }.sumOf { it.quantity }
        val wasted = history.filter { it.status == ProductStatus.WASTED.name }
        val tooMuch = wasted.filter { it.wasteReason == WasteReason.FAZLA_ALDIM.name }.sumOf { it.quantity }
        val disliked = wasted.any { it.wasteReason == WasteReason.BEGENMEDIM.name }
        val freshInStock = inStock.filter { today.daysUntil(it.expiry) > 2 }.sumOf { it.quantity }

        val weekly = (consumed + 3) / 4

        when {
            disliked && consumed == 0 -> ShoppingItem(
                name = sample.name.trim(),
                category = sample.category,
                quantity = 0,
                action = ShoppingAction.SKIP,
                reason = "Beğenmediğin için çöpe gitti, listeden çıkar",
            )

            consumed == 0 -> null

            freshInStock >= weekly -> ShoppingItem(
                name = sample.name.trim(),
                category = sample.category,
                quantity = 0,
                action = ShoppingAction.SKIP,
                reason = "Evde $freshInStock adet var, şimdilik alma",
            )

            tooMuch > 0 -> ShoppingItem(
                name = sample.name.trim(),
                category = sample.category,
                quantity = (weekly - freshInStock - 1).coerceAtLeast(1),
                action = ShoppingAction.BUY_LESS,
                reason = "Son 30 günde $tooMuch adet fazla aldığın için çöpe gitti",
            )

            else -> ShoppingItem(
                name = sample.name.trim(),
                category = sample.category,
                quantity = (weekly - freshInStock).coerceAtLeast(1),
                action = ShoppingAction.BUY,
                reason = "Son 30 günde $consumed adet tükettin",
            )
        }
    }.sortedWith(compareBy<ShoppingItem> { it.action.ordinal }.thenByDescending { it.quantity })
}
