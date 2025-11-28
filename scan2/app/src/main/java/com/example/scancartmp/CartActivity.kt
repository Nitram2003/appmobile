package com.example.scancartmp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.scancartmp.data.CartRepository
import com.example.scancartmp.databinding.ActivityCartBinding
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private val client = OkHttpClient()

    // IMPORTANTE → Usa la IP real de tu PC
    private val BACKEND_URL = "http://192.168.1.84:3000/create_preference"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnPay.setOnClickListener {
            crearPreferencia()
        }

        actualizarUI()
    }

    private fun actualizarUI() {
        val items = CartRepository.getItems()

        if (items.isEmpty()) {
            binding.txtTotal.text = "Total: $0"
            binding.listCart.adapter =
                ArrayAdapter(this, android.R.layout.simple_list_item_1, listOf("Carrito vacío"))
            return
        }

        val nombres = items.map { "${it.name} — $${it.price}" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, nombres)
        binding.listCart.adapter = adapter

        binding.txtTotal.text = "Total: $${CartRepository.total()}"
    }

    private fun crearPreferencia() {
        val items = CartRepository.getItems()
        if (items.isEmpty()) {
            Toast.makeText(this, "No hay productos en el carrito", Toast.LENGTH_SHORT).show()
            return
        }

        val itemsArray = JSONArray()
        for (p in items) {
            val obj = JSONObject()
            obj.put("title", p.name)
            obj.put("quantity", 1)
            obj.put("unit_price", p.price)
            itemsArray.put(obj)
        }

        val bodyJson = JSONObject()
        bodyJson.put("items", itemsArray)

        // 🟦 LOG PARA VERIFICAR JSON
        Log.e("JSON-ANDROID", bodyJson.toString())

        val requestBody = bodyJson.toString()
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(BACKEND_URL)
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                Log.e("BACKEND-ERROR", "ERROR: ${e.message}")
                runOnUiThread {
                    Toast.makeText(
                        this@CartActivity,
                        "Fallo conexión: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                Log.e("BACKEND-RESPUESTA", "BODY: $body")

                if (!response.isSuccessful || body.isNullOrEmpty()) {
                    runOnUiThread {
                        Toast.makeText(
                            this@CartActivity,
                            "Respuesta inválida del backend",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return
                }

                val json = JSONObject(body)
                val preferenceId = json.getString("id")

                val intent = Intent(this@CartActivity, PaymentActivity::class.java)
                intent.putExtra("preference_id", preferenceId)
                startActivity(intent)
            }
        })
    }
}
