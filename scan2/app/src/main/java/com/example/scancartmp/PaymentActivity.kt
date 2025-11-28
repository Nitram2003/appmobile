package com.example.scancartmp

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.scancartmp.databinding.ActivityPaymentBinding

class PaymentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPaymentBinding

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val preferenceId = intent.getStringExtra("preference_id")

        if (preferenceId.isNullOrEmpty()) {
            Toast.makeText(this, "Error: preferencia inválida", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val paymentUrl = "https://www.mercadopago.cl/checkout/v1/redirect?pref_id=$preferenceId"

        val webView = binding.webPayment
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()

        webView.loadUrl(paymentUrl)
    }
}
