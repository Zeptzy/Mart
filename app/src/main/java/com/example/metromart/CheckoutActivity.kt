package com.example.metromart

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class CheckoutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_checkout)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.checkoutMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<ImageView>(R.id.btnBackCheckout).setOnClickListener { finish() }

        // ── Load saved delivery address from SharedPreferences ────
        val prefs           = getSharedPreferences("MetromartUser", MODE_PRIVATE)
        val savedAddress    = prefs.getString("USER_ADDRESS", "") ?: ""
        val etDeliveryAddress = findViewById<EditText>(R.id.etDeliveryAddress)
        etDeliveryAddress.setText(if (savedAddress.isNotEmpty()) savedAddress else "")
        etDeliveryAddress.hint = if (savedAddress.isEmpty()) "Enter your full delivery address" else savedAddress

        // ── Fill order summary ────────────────────────────────────
        val summaryContainer = findViewById<LinearLayout>(R.id.orderSummaryContainer)
        CartManager.getItems().forEach { item ->
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            row.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }

            val emojiTv = TextView(this)
            emojiTv.text = item.emoji
            emojiTv.textSize = 20f
            emojiTv.layoutParams = LinearLayout.LayoutParams(dp(36), dp(36)).apply { marginEnd = dp(8) }
            emojiTv.gravity = Gravity.CENTER

            val nameTv = TextView(this)
            nameTv.text = "${item.name} x${item.quantity}"
            nameTv.textSize = 13f
            nameTv.setTextColor(Color.parseColor("#1A1A1A"))
            nameTv.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

            val priceTv = TextView(this)
            priceTv.text = "₱${"%.2f".format(item.price * item.quantity)}"
            priceTv.textSize = 13f
            priceTv.setTextColor(Color.parseColor("#1A7C3E"))
            priceTv.typeface = Typeface.DEFAULT_BOLD

            row.addView(emojiTv)
            row.addView(nameTv)
            row.addView(priceTv)
            summaryContainer.addView(row)
        }

        // ── Fill totals ───────────────────────────────────────────
        val subtotal = CartManager.getTotal()
        val total = subtotal + 49.0
        findViewById<TextView>(R.id.tvCheckoutSubtotal).text = "₱${"%.2f".format(subtotal)}"
        findViewById<TextView>(R.id.tvCheckoutTotal).text = "₱${"%.2f".format(total)}"

        // ── Place Order ───────────────────────────────────────────
        findViewById<MaterialButton>(R.id.btnPlaceOrder).setOnClickListener {
            val address = etDeliveryAddress.text.toString().trim()
            if (address.isEmpty()) {
                Toast.makeText(this, "Please enter your delivery address", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val paymentGroup = findViewById<RadioGroup>(R.id.paymentGroup)
            val selectedPayment = when (paymentGroup.checkedRadioButtonId) {
                R.id.rbGcash -> "GCash"
                R.id.rbMaya  -> "Maya"
                R.id.rbCard  -> "Credit/Debit Card"
                R.id.rbCOD   -> "Cash on Delivery"
                else         -> "Cash on Delivery"
            }

            val intent = Intent(this, OrderConfirmationActivity::class.java)
            intent.putExtra("ADDRESS", address)
            intent.putExtra("PAYMENT", selectedPayment)
            intent.putExtra("TOTAL", total)
            startActivity(intent)
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}