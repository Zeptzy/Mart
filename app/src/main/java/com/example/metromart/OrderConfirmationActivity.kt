package com.example.metromart

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class OrderConfirmationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_order_confirmation)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.confirmationMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val address = intent.getStringExtra("ADDRESS") ?: ""
        val payment = intent.getStringExtra("PAYMENT") ?: "Cash on Delivery"
        val total   = intent.getDoubleExtra("TOTAL", 0.0)

        // ✅ Save order to OrderManager BEFORE clearing cart
        val cartItems = CartManager.getItems()
        val orderNum  = OrderManager.addOrder(cartItems, address, payment, total)

        // Simulate status progression
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            OrderManager.updateStatus(orderNum, "Processing")
        }, 5000)
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            OrderManager.updateStatus(orderNum, "Out for Delivery")
        }, 10000)
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            OrderManager.updateStatus(orderNum, "Delivered")
        }, 20000)

        // Set UI
        findViewById<TextView>(R.id.tvOrderNumber).text    = "Order #$orderNum"
        findViewById<TextView>(R.id.tvConfirmAddress).text = address
        findViewById<TextView>(R.id.tvConfirmPayment).text = payment
        findViewById<TextView>(R.id.tvConfirmTotal).text   = "₱${"%.2f".format(total)}"
        findViewById<TextView>(R.id.tvConfirmETA).text     = "Today, within 90 minutes"

        // Clear cart after saving order
        CartManager.clear()

        // Back to Home
        findViewById<MaterialButton>(R.id.btnBackToHome).setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }
}