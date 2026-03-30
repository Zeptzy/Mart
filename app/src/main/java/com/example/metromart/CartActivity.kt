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

class CartActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cart)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.cartMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<ImageView>(R.id.btnBackCart).setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.btnShopNow).setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.btnCheckout).setOnClickListener {
            startActivity(Intent(this, CheckoutActivity::class.java))
        }

        refreshCart()
    }

    override fun onResume() {
        super.onResume()
        refreshCart()
    }

    private fun refreshCart() {
        val items = CartManager.getItems()
        val emptyView   = findViewById<LinearLayout>(R.id.emptyCartView)
        val scrollView  = findViewById<ScrollView>(R.id.cartScrollView)
        val checkoutBar = findViewById<LinearLayout>(R.id.checkoutBar)
        val container   = findViewById<LinearLayout>(R.id.cartItemsContainer)
        val tvCount     = findViewById<TextView>(R.id.tvCartItemCount)
        val tvSubtotal  = findViewById<TextView>(R.id.tvSubtotal)
        val tvTotal     = findViewById<TextView>(R.id.tvTotal)

        if (items.isEmpty()) {
            emptyView.visibility   = android.view.View.VISIBLE
            scrollView.visibility  = android.view.View.GONE
            checkoutBar.visibility = android.view.View.GONE
            tvCount.text = "0 items"
            return
        }

        emptyView.visibility   = android.view.View.GONE
        scrollView.visibility  = android.view.View.VISIBLE
        checkoutBar.visibility = android.view.View.VISIBLE

        tvCount.text = "${CartManager.getCount()} item(s)"
        val subtotal = CartManager.getTotal()
        tvSubtotal.text = "₱${"%.2f".format(subtotal)}"
        tvTotal.text    = "₱${"%.2f".format(subtotal + 49.0)}"

        container.removeAllViews()
        items.forEach { item -> container.addView(createCartItemView(item)) }
    }

    private fun createCartItemView(item: CartManager.CartItem): LinearLayout {
        val card = LinearLayout(this)
        card.orientation = LinearLayout.HORIZONTAL
        card.gravity = Gravity.CENTER_VERTICAL
        card.setBackgroundResource(R.drawable.info_card_bg)
        card.setPadding(dp(14), dp(14), dp(14), dp(14))
        card.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(10) }

        // Emoji
        val emoji = TextView(this)
        emoji.text = item.emoji
        emoji.textSize = 36f
        emoji.gravity = Gravity.CENTER
        emoji.layoutParams = LinearLayout.LayoutParams(dp(56), dp(56)).apply { marginEnd = dp(12) }
        card.addView(emoji)

        // Info column
        val info = LinearLayout(this)
        info.orientation = LinearLayout.VERTICAL
        info.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

        val name = TextView(this)
        name.text = item.name
        name.textSize = 14f
        name.setTextColor(Color.parseColor("#1A1A1A"))
        name.typeface = Typeface.DEFAULT_BOLD
        info.addView(name)

        val store = TextView(this)
        store.text = item.store
        store.textSize = 11f
        store.setTextColor(Color.parseColor("#888888"))
        info.addView(store)

        val price = TextView(this)
        price.text = "₱${"%.2f".format(item.price)}"
        price.textSize = 13f
        price.setTextColor(Color.parseColor("#1A7C3E"))
        price.typeface = Typeface.DEFAULT_BOLD
        info.addView(price)

        card.addView(info)

        // Quantity controls
        val qtyRow = LinearLayout(this)
        qtyRow.orientation = LinearLayout.HORIZONTAL
        qtyRow.gravity = Gravity.CENTER_VERTICAL
        qtyRow.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        val btnMinus = TextView(this)
        btnMinus.text = "−"
        btnMinus.textSize = 18f
        btnMinus.setTextColor(Color.WHITE)
        btnMinus.gravity = Gravity.CENTER
        btnMinus.setBackgroundResource(R.drawable.add_btn_bg)
        btnMinus.layoutParams = LinearLayout.LayoutParams(dp(30), dp(30))

        val tvQty = TextView(this)
        tvQty.text = item.quantity.toString()
        tvQty.textSize = 15f
        tvQty.setTextColor(Color.parseColor("#1A1A1A"))
        tvQty.typeface = Typeface.DEFAULT_BOLD
        tvQty.gravity = Gravity.CENTER
        tvQty.layoutParams = LinearLayout.LayoutParams(dp(36), LinearLayout.LayoutParams.WRAP_CONTENT)

        val btnPlus = TextView(this)
        btnPlus.text = "+"
        btnPlus.textSize = 18f
        btnPlus.setTextColor(Color.WHITE)
        btnPlus.gravity = Gravity.CENTER
        btnPlus.setBackgroundResource(R.drawable.add_btn_bg)
        btnPlus.layoutParams = LinearLayout.LayoutParams(dp(30), dp(30))

        btnMinus.setOnClickListener {
            CartManager.updateQuantity(item.name, item.quantity - 1)
            refreshCart()
        }

        btnPlus.setOnClickListener {
            CartManager.updateQuantity(item.name, item.quantity + 1)
            refreshCart()
        }

        qtyRow.addView(btnMinus)
        qtyRow.addView(tvQty)
        qtyRow.addView(btnPlus)
        card.addView(qtyRow)

        return card
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}