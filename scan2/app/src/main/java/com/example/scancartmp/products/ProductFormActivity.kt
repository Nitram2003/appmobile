package com.example.scancartmp.products

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.scancartmp.data.ProductRepository
import com.example.scancartmp.databinding.ActivityProductFormBinding
import com.example.scancartmp.model.Product
import java.util.UUID

class ProductFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductFormBinding
    private var editProduct: Product? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ProductRepository.load(this)

        val productId = intent.getStringExtra("productId")
        editProduct = productId?.let { ProductRepository.getById(it) }

        if (editProduct != null) {
            title = "Editar Producto"
            binding.editName.setText(editProduct!!.name)
            binding.editPrice.setText(editProduct!!.price.toString())
            binding.editBarcode.setText(editProduct!!.barcode)
            binding.editStock.setText(editProduct!!.stock.toString())
        } else {
            title = "Agregar Producto"
        }

        binding.btnSave.setOnClickListener {
            saveProduct()
        }
    }

    private fun saveProduct() {
        val name = binding.editName.text.toString().trim()
        val price = binding.editPrice.text.toString().trim()
        val barcode = binding.editBarcode.text.toString().trim()
        val stock = binding.editStock.text.toString().trim()

        if (name.isEmpty() || price.isEmpty() || barcode.isEmpty() || stock.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (editProduct == null) {
            val newProduct = Product(
                id = UUID.randomUUID().toString(),
                name = name,
                price = price.toInt(),
                barcode = barcode,
                stock = stock.toInt(),
                imageRes = null
            )
            ProductRepository.add(newProduct)

        } else {
            editProduct!!.name = name
            editProduct!!.price = price.toInt()
            editProduct!!.barcode = barcode
            editProduct!!.stock = stock.toInt()

            ProductRepository.update(editProduct!!)
        }

        ProductRepository.save(this)
        ProductRepository.reload(this)

        Toast.makeText(this, "Producto guardado", Toast.LENGTH_SHORT).show()
        finish()
    }
}
