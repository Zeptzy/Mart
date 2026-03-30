package com.example.metromart

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

data class Product(
    val name: String,
    val price: String,
    val emoji: String,
    val store: String
)

class CategoryActivity : AppCompatActivity() {

    private val allProducts = mapOf(
        "Groceries" to listOf(
            Product("Fresh Milk 1L",    "₱89.00",  "🥛", "Robinsons"),
            Product("Eggs 12pcs",       "₱120.00", "🥚", "S&R"),
            Product("Rice 5kg",         "₱285.00", "🍚", "Landmark"),
            Product("Cooking Oil 1L",   "₱95.00",  "🫙", "AllDay"),
            Product("Chicken Breast",   "₱180.00", "🍗", "Robinsons"),
            Product("Instant Noodles",  "₱12.00",  "🍜", "S&R"),
            Product("Canned Tuna",      "₱45.00",  "🐟", "AllDay"),
            Product("Bread Loaf",       "₱65.00",  "🍞", "Landmark")
        ),
        "Medicine" to listOf(
            Product("Paracetamol 500mg","₱8.00",   "💊", "Watsons"),
            Product("Vitamin C 500mg",  "₱15.00",  "🍊", "Watsons"),
            Product("Biogesic 10s",     "₱45.00",  "💊", "Watsons"),
            Product("Alaxan FR",        "₱65.00",  "💊", "Watsons"),
            Product("Imodium 2mg",      "₱35.00",  "💊", "Watsons"),
            Product("Betadine 60ml",    "₱89.00",  "🧴", "Watsons"),
            Product("Band-Aid 10s",     "₱55.00",  "🩹", "Watsons"),
            Product("Strepsils Lozenges","₱75.00", "🍬", "Watsons")
        ),
        "Beauty" to listOf(
            Product("Shampoo 200ml",    "₱199.00", "🧴", "Watsons"),
            Product("Face Wash 100ml",  "₱149.00", "🧼", "Watsons"),
            Product("Sunscreen SPF50",  "₱299.00", "☀️", "Watsons"),
            Product("Lipstick",         "₱350.00", "💄", "Watsons"),
            Product("Moisturizer 50ml", "₱249.00", "🧴", "Watsons"),
            Product("Mascara",          "₱199.00", "👁️", "Watsons"),
            Product("BB Cream",         "₱275.00", "✨", "Watsons"),
            Product("Perfume 50ml",     "₱599.00", "🌸", "Watsons")
        ),
        "Pets" to listOf(
            Product("Dog Food 1kg",     "₱189.00", "🐕", "S&R"),
            Product("Cat Food 500g",    "₱145.00", "🐈", "S&R"),
            Product("Pet Shampoo",      "₱125.00", "🛁", "Robinsons"),
            Product("Dog Treats 200g",  "₱99.00",  "🦴", "S&R"),
            Product("Cat Litter 5L",    "₱199.00", "🪣", "Robinsons"),
            Product("Pet Vitamins",     "₱155.00", "💊", "Watsons"),
            Product("Chew Toy",         "₱89.00",  "🧸", "Robinsons"),
            Product("Pet Collar",       "₱75.00",  "🐾", "AllDay")
        ),
        "Baby" to listOf(
            Product("Baby Diapers 20s", "₱299.00", "👶", "S&R"),
            Product("Baby Wipes 80s",   "₱149.00", "🧻", "Robinsons"),
            Product("Baby Shampoo",     "₱189.00", "🧴", "Watsons"),
            Product("Baby Powder",      "₱99.00",  "✨", "Robinsons"),
            Product("Baby Lotion",      "₱145.00", "🍼", "Watsons"),
            Product("Baby Cereal",      "₱125.00", "🥣", "S&R"),
            Product("Baby Formula",     "₱799.00", "🍼", "S&R"),
            Product("Baby Bottle",      "₱199.00", "🍼", "Robinsons")
        ),
        "Bakery" to listOf(
            Product("Pandesal 10pcs",   "₱45.00",  "🍞", "Robinsons"),
            Product("Ensaymada 6pcs",   "₱85.00",  "🥐", "Robinsons"),
            Product("Chocolate Cake",   "₱399.00", "🎂", "Landmark"),
            Product("Croissant 4pcs",   "₱120.00", "🥐", "Landmark"),
            Product("Muffin 4pcs",      "₱99.00",  "🧁", "Robinsons"),
            Product("Cheesecake Slice", "₱149.00", "🍰", "Landmark"),
            Product("Donuts 6pcs",      "₱155.00", "🍩", "AllDay"),
            Product("Banana Bread",     "₱185.00", "🍌", "Robinsons")
        ),
        "Toys" to listOf(
            Product("LEGO Classic",     "₱899.00", "🧱", "Landmark"),
            Product("Barbie Doll",      "₱599.00", "👧", "Landmark"),
            Product("RC Car",           "₱799.00", "🚗", "Robinsons"),
            Product("Board Game",       "₱499.00", "🎲", "Robinsons"),
            Product("Action Figure",    "₱349.00", "🦸", "Landmark"),
            Product("Stuffed Bear",     "₱299.00", "🧸", "AllDay"),
            Product("Puzzle 500pcs",    "₱399.00", "🧩", "Robinsons"),
            Product("Play-Doh Set",     "₱249.00", "🎨", "Landmark")
        ),
        "Books" to listOf(
            Product("Harry Potter Vol.1","₱499.00", "📖", "Landmark"),
            Product("Rich Dad Poor Dad","₱349.00",  "📗", "Landmark"),
            Product("Atomic Habits",    "₱399.00",  "📘", "Robinsons"),
            Product("Children's ABC",   "₱149.00",  "🔤", "Robinsons"),
            Product("Coloring Book",    "₱99.00",   "🎨", "AllDay"),
            Product("Recipe Book",      "₱299.00",  "👨‍🍳", "Landmark"),
            Product("Self Help Book",   "₱375.00",  "💡", "Robinsons"),
            Product("Comic Book",       "₱129.00",  "💬", "AllDay")
        )
    )

    private val categoryColors = mapOf(
        "Groceries" to "#1A7C3E", "Medicine" to "#C62828",
        "Beauty"    to "#AD1457", "Pets"     to "#E64A19",
        "Baby"      to "#1565C0", "Bakery"   to "#F57F17",
        "Toys"      to "#6A1B9A", "Books"    to "#00695C"
    )

    private val categorySubtitles = mapOf(
        "Groceries" to "Fresh items delivered fast",
        "Medicine"  to "Health essentials at your door",
        "Beauty"    to "Look and feel your best",
        "Pets"      to "Everything for your fur babies",
        "Baby"      to "Safe products for your little one",
        "Bakery"    to "Freshly baked goods daily",
        "Toys"      to "Fun for kids of all ages",
        "Books"     to "Knowledge delivered to you"
    )

    private val categoryIcons = mapOf(
        "Groceries" to "🛒", "Medicine" to "💊",
        "Beauty"    to "💄", "Pets"     to "🐾",
        "Baby"      to "🍼", "Bakery"   to "🥐",
        "Toys"      to "🧸", "Books"    to "📚"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_category)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.categoryMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val categoryName = intent.getStringExtra("CATEGORY_NAME") ?: "Groceries"
        val color        = categoryColors[categoryName] ?: "#1A7C3E"
        val products     = allProducts[categoryName] ?: emptyList()

        findViewById<LinearLayout>(R.id.categoryHeader).setBackgroundColor(Color.parseColor(color))
        findViewById<TextView>(R.id.tvCategoryTitle).text    = categoryName
        findViewById<TextView>(R.id.tvCategoryIcon).text    = categoryIcons[categoryName] ?: "🛒"
        findViewById<TextView>(R.id.tvCategorySubtitle).text = categorySubtitles[categoryName] ?: ""
        findViewById<TextView>(R.id.tvProductCount).text    = "${products.size} products available"

        findViewById<ImageView>(R.id.btnBackCategory).setOnClickListener { finish() }

        // Cart icon opens CartActivity
        findViewById<TextView>(R.id.tvCartCount).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        updateCartBadge(color)
        buildProductGrid(products, color)
    }

    override fun onResume() {
        super.onResume()
        val color = categoryColors[intent.getStringExtra("CATEGORY_NAME") ?: "Groceries"] ?: "#1A7C3E"
        updateCartBadge(color)
    }

    private fun updateCartBadge(color: String) {
        val count = CartManager.getCount()
        findViewById<TextView>(R.id.tvCartCount).text = "🛒 $count"

        val cartBar     = findViewById<LinearLayout>(R.id.cartBar)
        val tvSummary   = findViewById<TextView>(R.id.tvCartSummary)

        if (count > 0) {
            cartBar.visibility = android.view.View.VISIBLE
            cartBar.setBackgroundColor(Color.parseColor(color))
            tvSummary.text = "$count item(s) • ₱${"%.2f".format(CartManager.getTotal())}"
        } else {
            cartBar.visibility = android.view.View.GONE
        }
    }

    private fun buildProductGrid(products: List<Product>, color: String) {
        val grid = findViewById<LinearLayout>(R.id.productGrid)
        grid.removeAllViews()

        for (i in products.indices step 2) {
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }

            row.addView(createProductCard(products[i], color))

            if (i + 1 < products.size) {
                val space = android.view.View(this)
                space.layoutParams = LinearLayout.LayoutParams(dp(12), 1)
                row.addView(space)
                row.addView(createProductCard(products[i + 1], color))
            } else {
                val placeholder = android.view.View(this)
                placeholder.layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
                row.addView(placeholder)
            }

            grid.addView(row)
        }
    }

    private fun createProductCard(product: Product, color: String): LinearLayout {
        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        card.setBackgroundResource(R.drawable.store_card_bg)
        card.setPadding(dp(12), dp(14), dp(12), dp(14))

        val emoji = TextView(this)
        emoji.text = product.emoji
        emoji.textSize = 38f
        emoji.gravity = Gravity.CENTER
        emoji.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(8) }
        card.addView(emoji)

        val name = TextView(this)
        name.text = product.name
        name.textSize = 13f
        name.setTextColor(Color.parseColor("#1A1A1A"))
        name.typeface = android.graphics.Typeface.DEFAULT_BOLD
        name.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(2) }
        card.addView(name)

        val store = TextView(this)
        store.text = product.store
        store.textSize = 11f
        store.setTextColor(Color.parseColor("#888888"))
        store.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(10) }
        card.addView(store)

        val bottomRow = LinearLayout(this)
        bottomRow.orientation = LinearLayout.HORIZONTAL
        bottomRow.gravity = Gravity.CENTER_VERTICAL
        bottomRow.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        )

        val price = TextView(this)
        price.text = product.price
        price.textSize = 14f
        price.setTextColor(Color.parseColor(color))
        price.typeface = android.graphics.Typeface.DEFAULT_BOLD
        price.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        bottomRow.addView(price)

        val addBtn = TextView(this)
        addBtn.text = "+"
        addBtn.textSize = 18f
        addBtn.setTextColor(Color.WHITE)
        addBtn.typeface = android.graphics.Typeface.DEFAULT_BOLD
        addBtn.gravity = Gravity.CENTER
        addBtn.setBackgroundResource(R.drawable.add_btn_bg)
        addBtn.layoutParams = LinearLayout.LayoutParams(dp(32), dp(32))
        addBtn.setPadding(0, 0, 0, dp(2))

        addBtn.setOnClickListener {
            CartManager.addItem(product)
            updateCartBadge(color)
            Toast.makeText(this, "${product.name} added to cart! 🛒", Toast.LENGTH_SHORT).show()
        }

        bottomRow.addView(addBtn)
        card.addView(bottomRow)
        return card
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}