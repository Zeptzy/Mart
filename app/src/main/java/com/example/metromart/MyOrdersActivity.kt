package com.example.metromart

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class MyOrdersActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_my_orders)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.myOrdersMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<ImageView>(R.id.btnBackOrders).setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.btnShopNowOrders).setOnClickListener {
            finish()
        }

        loadOrders()
    }

    override fun onResume() {
        super.onResume()
        loadOrders()
    }

    private fun loadOrders() {
        val orders      = OrderManager.getOrders()
        val emptyView   = findViewById<LinearLayout>(R.id.emptyOrdersView)
        val scrollView  = findViewById<ScrollView>(R.id.ordersScrollView)
        val container   = findViewById<LinearLayout>(R.id.ordersContainer)
        val tvCount     = findViewById<TextView>(R.id.tvOrderCount)

        tvCount.text = "${orders.size} order${if (orders.size != 1) "s" else ""}"

        if (orders.isEmpty()) {
            emptyView.visibility  = View.VISIBLE
            scrollView.visibility = View.GONE
            return
        }

        emptyView.visibility  = View.GONE
        scrollView.visibility = View.VISIBLE
        container.removeAllViews()

        orders.forEach { order ->
            container.addView(createOrderCard(order))
        }
    }

    private fun createOrderCard(order: OrderManager.Order): LinearLayout {
        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setBackgroundResource(R.drawable.info_card_bg)
        card.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(12) }

        // ── Header row ────────────────────────────────────────────
        val header = LinearLayout(this)
        header.orientation = LinearLayout.HORIZONTAL
        header.gravity = Gravity.CENTER_VERTICAL
        header.setPadding(dp(16), dp(14), dp(16), dp(10))
        header.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        val orderInfo = LinearLayout(this)
        orderInfo.orientation = LinearLayout.VERTICAL
        orderInfo.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

        val orderNum = TextView(this)
        orderNum.text = order.orderNumber
        orderNum.textSize = 14f
        orderNum.setTextColor(Color.parseColor("#1A1A1A"))
        orderNum.typeface = Typeface.DEFAULT_BOLD
        orderInfo.addView(orderNum)

        val dateText = TextView(this)
        dateText.text = order.date
        dateText.textSize = 11f
        dateText.setTextColor(Color.parseColor("#888888"))
        orderInfo.addView(dateText)

        header.addView(orderInfo)

        // Status badge
        val statusBadge = TextView(this)
        statusBadge.text = order.status
        statusBadge.textSize = 11f
        statusBadge.typeface = Typeface.DEFAULT_BOLD
        statusBadge.setPadding(dp(10), dp(4), dp(10), dp(4))

        when (order.status) {
            "Pending"          -> { statusBadge.setTextColor(Color.parseColor("#F57F17")); statusBadge.setBackgroundResource(R.drawable.category_bg_yellow) }
            "Processing"       -> { statusBadge.setTextColor(Color.parseColor("#1565C0")); statusBadge.setBackgroundResource(R.drawable.category_bg_blue) }
            "Out for Delivery" -> { statusBadge.setTextColor(Color.parseColor("#E64A19")); statusBadge.setBackgroundResource(R.drawable.category_bg_orange) }
            "Delivered"        -> { statusBadge.setTextColor(Color.parseColor("#1A7C3E")); statusBadge.setBackgroundResource(R.drawable.category_bg_green) }
        }

        header.addView(statusBadge)
        card.addView(header)

        // ── Divider ───────────────────────────────────────────────
        val divider = View(this)
        divider.setBackgroundColor(Color.parseColor("#F0F0F0"))
        divider.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(1)
        )
        card.addView(divider)

        // ── Product list ──────────────────────────────────────────
        val productSection = LinearLayout(this)
        productSection.orientation = LinearLayout.VERTICAL
        productSection.setPadding(dp(16), dp(10), dp(16), dp(10))

        val productsLabel = TextView(this)
        productsLabel.text = "ITEMS ORDERED"
        productsLabel.textSize = 10f
        productsLabel.setTextColor(Color.parseColor("#888888"))
        productsLabel.typeface = Typeface.DEFAULT_BOLD
        productsLabel.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(8) }
        productSection.addView(productsLabel)

        order.items.forEach { item ->
            val itemRow = LinearLayout(this)
            itemRow.orientation = LinearLayout.HORIZONTAL
            itemRow.gravity = Gravity.CENTER_VERTICAL
            itemRow.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(6) }

            val itemEmoji = TextView(this)
            itemEmoji.text = item.emoji
            itemEmoji.textSize = 20f
            itemEmoji.gravity = Gravity.CENTER
            itemEmoji.layoutParams = LinearLayout.LayoutParams(dp(36), dp(36)).apply { marginEnd = dp(10) }
            itemRow.addView(itemEmoji)

            val itemName = TextView(this)
            itemName.text = "${item.name} x${item.quantity}"
            itemName.textSize = 13f
            itemName.setTextColor(Color.parseColor("#1A1A1A"))
            itemName.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            itemRow.addView(itemName)

            val itemPrice = TextView(this)
            itemPrice.text = "₱${"%.2f".format(item.price * item.quantity)}"
            itemPrice.textSize = 13f
            itemPrice.setTextColor(Color.parseColor("#1A7C3E"))
            itemPrice.typeface = Typeface.DEFAULT_BOLD
            itemRow.addView(itemPrice)

            productSection.addView(itemRow)
        }

        card.addView(productSection)

        // ── Divider ───────────────────────────────────────────────
        val divider2 = View(this)
        divider2.setBackgroundColor(Color.parseColor("#F0F0F0"))
        divider2.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(1)
        )
        card.addView(divider2)

        // ── Order summary ─────────────────────────────────────────
        val summarySection = LinearLayout(this)
        summarySection.orientation = LinearLayout.VERTICAL
        summarySection.setPadding(dp(16), dp(10), dp(16), dp(14))

        // Delivery address
        addSummaryRow(summarySection, "📍 Address", order.address, "#888888")
        addSummaryRow(summarySection, "💳 Payment", order.paymentMethod, "#888888")
        addSummaryRow(summarySection, "📦 Subtotal", "₱${"%.2f".format(order.subtotal)}", "#1A1A1A")
        addSummaryRow(summarySection, "🛵 Delivery Fee", "₱${"%.2f".format(order.deliveryFee)}", "#1A1A1A")

        // Total row
        val totalRow = LinearLayout(this)
        totalRow.orientation = LinearLayout.HORIZONTAL
        totalRow.gravity = Gravity.CENTER_VERTICAL
        totalRow.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(6) }

        val totalLabel = TextView(this)
        totalLabel.text = "Total Amount"
        totalLabel.textSize = 14f
        totalLabel.setTextColor(Color.parseColor("#1A1A1A"))
        totalLabel.typeface = Typeface.DEFAULT_BOLD
        totalLabel.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

        val totalValue = TextView(this)
        totalValue.text = "₱${"%.2f".format(order.total)}"
        totalValue.textSize = 15f
        totalValue.setTextColor(Color.parseColor("#1A7C3E"))
        totalValue.typeface = Typeface.DEFAULT_BOLD

        totalRow.addView(totalLabel)
        totalRow.addView(totalValue)
        summarySection.addView(totalRow)

        card.addView(summarySection)

        return card
    }

    private fun addSummaryRow(parent: LinearLayout, label: String, value: String, valueColor: String) {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(4) }

        val labelTv = TextView(this)
        labelTv.text = label
        labelTv.textSize = 12f
        labelTv.setTextColor(Color.parseColor("#888888"))
        labelTv.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

        val valueTv = TextView(this)
        valueTv.text = value
        valueTv.textSize = 12f
        valueTv.setTextColor(Color.parseColor(valueColor))
        valueTv.gravity = Gravity.END
        valueTv.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { marginStart = dp(8) }

        row.addView(labelTv)
        row.addView(valueTv)
        parent.addView(row)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}