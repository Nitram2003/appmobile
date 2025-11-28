package com.example.scancartmp.data

import com.example.scancartmp.model.Product

object CartRepository {
    private val items = mutableListOf<Product>()

    fun addProduct(product: Product) {
        items.add(product)
    }

    fun getItems(): List<Product> = items.toList()

    fun clear() {
        items.clear()
    }

    fun total(): Int = items.sumOf { it.price }
}
