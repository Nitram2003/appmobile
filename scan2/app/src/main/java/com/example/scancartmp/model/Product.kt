package com.example.scancartmp.model

data class Product(
    val id: String,
    var name: String,
    var price: Int,
    var barcode: String,
    var stock: Int,
    var imageRes: String? = null
)
