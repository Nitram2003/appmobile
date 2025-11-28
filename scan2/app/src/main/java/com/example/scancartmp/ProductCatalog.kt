package com.example.scancartmp

import android.content.Context
import com.example.scancartmp.data.ProductRepository
import com.example.scancartmp.model.Product

object ProductCatalog {

    fun getProductByCode(context: Context, code: String): Product? {
        ProductRepository.load(context)
        return ProductRepository.findByBarcode(code)
    }
}
