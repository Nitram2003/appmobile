package com.example.scancartmp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.scancartmp.data.CartRepository
import com.example.scancartmp.databinding.ActivityMainBinding
import com.google.zxing.integration.android.IntentIntegrator

// IMPORT CORRECTO (según tu estructura real)
import com.example.scancartmp.products.ProductListActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnScan.setOnClickListener {
            startScan()
        }

        binding.btnCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.btnCrud.setOnClickListener {
            startActivity(Intent(this, ProductListActivity::class.java))
        }
    }

    private fun startScan() {
        val integrator = IntentIntegrator(this)
        integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES)
        integrator.setPrompt("Escanea el código de barras del producto")
        integrator.setCameraId(0)
        integrator.setBeepEnabled(true)
        integrator.setBarcodeImageEnabled(false)
        integrator.initiateScan()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (result == null) {
            super.onActivityResult(requestCode, resultCode, data)
            return
        }

        if (result.contents == null) {
            Toast.makeText(this, "Escaneo cancelado", Toast.LENGTH_SHORT).show()
        } else {
            val code = result.contents
            val producto = ProductCatalog.getProductByCode(this, code)

            if (producto != null) {
                CartRepository.addProduct(producto)
                Toast.makeText(this, "${producto.name} agregado al carrito", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Producto no encontrado para código: $code", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
