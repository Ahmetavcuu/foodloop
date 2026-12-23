package com.foodloop.app.data

import com.foodloop.app.premium.FREE_PRODUCT_LIMIT
import com.foodloop.app.premium.PremiumStore
import com.foodloop.app.reminder.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate

class ProductRepository(
    private val dao: ProductDao,
    private val scheduler: ReminderScheduler,
    private val premiumStore: PremiumStore,
) {

    val activeProducts: Flow<List<Product>> = dao.observeActive()

    val allProducts: Flow<List<Product>> = dao.observeAll()

    private val premiumState = MutableStateFlow(premiumStore.isPremium())

    val premium: StateFlow<Boolean> = premiumState.asStateFlow()

    suspend fun canAddProduct(): Boolean =
        premiumState.value || dao.observeActive().first().size < FREE_PRODUCT_LIMIT

    suspend fun add(product: Product): Boolean {
        if (!canAddProduct()) return false
        val id = dao.insert(product)
        scheduler.schedule(product.copy(id = id), premiumState.value)
        return true
    }

    suspend fun setPremium(enabled: Boolean) {
        premiumStore.setPremium(enabled)
        premiumState.value = enabled
        dao.observeActive().first().forEach { product ->
            scheduler.cancel(product.id)
            scheduler.schedule(product, enabled)
        }
    }

    suspend fun markConsumed(product: Product, today: LocalDate) {
        dao.update(
            product.copy(
                status = ProductStatus.CONSUMED.name,
                closedDate = today.toString(),
            )
        )
        scheduler.cancel(product.id)
    }

    suspend fun markWasted(product: Product, reason: WasteReason, today: LocalDate) {
        dao.update(
            product.copy(
                status = ProductStatus.WASTED.name,
                closedDate = today.toString(),
                wasteReason = reason.name,
            )
        )
        scheduler.cancel(product.id)
    }

    suspend fun delete(product: Product) {
        dao.delete(product)
        scheduler.cancel(product.id)
    }
}
