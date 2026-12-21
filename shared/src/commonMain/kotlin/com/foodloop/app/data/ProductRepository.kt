package com.foodloop.app.data

import com.foodloop.app.reminder.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

class ProductRepository(
    private val dao: ProductDao,
    private val scheduler: ReminderScheduler,
) {

    val activeProducts: Flow<List<Product>> = dao.observeActive()

    val allProducts: Flow<List<Product>> = dao.observeAll()

    suspend fun add(product: Product) {
        val id = dao.insert(product)
        scheduler.schedule(product.copy(id = id))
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
