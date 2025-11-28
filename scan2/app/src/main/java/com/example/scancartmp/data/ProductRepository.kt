package com.example.scancartmp.data

import android.content.Context
import com.example.scancartmp.model.Product
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

object ProductRepository {

    private var products = mutableListOf<Product>()

    fun load(context: Context) {

        val internalFile = File(context.filesDir, "products.json")

        // 🟢 Si ya existe JSON interno → cargar SIEMPRE desde él
        if (internalFile.exists()) {
            val json = internalFile.readText()
            val type = object : TypeToken<MutableList<Product>>() {}.type
            products = Gson().fromJson(json, type) ?: mutableListOf()
            return
        }

        // 🟡 Si NO existe → cargar desde raw
        val rawId = context.resources.getIdentifier("products", "raw", context.packageName)

        if (rawId == 0) {
            // Evita crash si products.json no existe en raw
            products = mutableListOf()
            save(context)
            return
        }

        val json = context.resources.openRawResource(rawId)
            .bufferedReader().use { it.readText() }

        val type = object : TypeToken<MutableList<Product>>() {}.type
        products = Gson().fromJson(json, type) ?: mutableListOf()

        // Copiar RAW al archivo interno editable
        internalFile.writeText(json)
    }

    fun reload(context: Context) {
        // Recarga dados del archivo interno
        val internalFile = File(context.filesDir, "products.json")
        if (internalFile.exists()) {
            val json = internalFile.readText()
            val type = object : TypeToken<MutableList<Product>>() {}.type
            products = Gson().fromJson(json, type) ?: mutableListOf()
        }
    }

    fun getAll(): List<Product> = products

    fun getById(id: String): Product? =
        products.find { it.id == id }

    fun findByBarcode(barcode: String): Product? =
        products.find { it.barcode == barcode }

    fun add(product: Product) {
        products.add(product)
    }

    fun update(product: Product) {
        val index = products.indexOfFirst { it.id == product.id }
        if (index != -1) {
            products[index] = product
        }
    }

    fun delete(id: String) {
        products.removeAll { it.id == id }
    }

    fun save(context: Context) {
        val json = Gson().toJson(products)
        val file = File(context.filesDir, "products.json")
        file.writeText(json)
    }
}
