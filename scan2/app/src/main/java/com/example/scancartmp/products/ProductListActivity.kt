package com.example.scancartmp.products

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.scancartmp.data.ProductRepository
import com.example.scancartmp.databinding.ActivityProductListBinding

class ProductListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerProducts.layoutManager = LinearLayoutManager(this)

        binding.btnAddProduct.setOnClickListener {
            startActivity(Intent(this, ProductFormActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()

        // 🔥 Recargar los datos del archivo interno
        ProductRepository.reload(this)

        // 🔥 Actualizar la lista con datos nuevos
        binding.recyclerProducts.adapter = ProductListAdapter(
            ProductRepository.getAll(),
            onEdit = { product ->
                val i = Intent(this, ProductFormActivity::class.java)
                i.putExtra("productId", product.id)
                startActivity(i)
            },
            onDelete = { product ->
                ProductRepository.delete(product.id)
                ProductRepository.save(this)
                onResume() // 🔥 actualizar vista inmediatamente
            }
        )
    }
}
