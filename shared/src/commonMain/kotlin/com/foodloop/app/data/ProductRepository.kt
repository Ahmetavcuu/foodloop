package com.foodloop.app.data

import kotlinx.coroutines.flow.Flow

class ProductRepository(private val dao: ProductDao) {

    val activeProducts: Flow<List<Product>> = dao.observeActive()

    suspend fun add(product: Product) {
        dao.insert(product)
    }

    suspend fun delete(product: Product) {
        dao.delete(product)
    }
}
