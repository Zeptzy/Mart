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
import java.util.Calendar

class StoreActivity : AppCompatActivity() {

    data class StoreInfo(
        val name: String,
        val emoji: String,
        val type: String,
        val color: String,
        val description: String,
        val hours: String,
        val openHour: Int,    // 24hr format
        val closeHour: Int,   // 24hr format
        val location: String,
        val minOrder: String,
        val branches: String
    )

    private val storeInfoMap = mapOf(
        "S&R" to StoreInfo(
            name        = "S&R Membership Shopping",
            emoji       = "🏪",
            type        = "Membership Warehouse",
            color       = "#C62828",
            description = "Bulk items & exclusive member deals",
            hours       = "9AM – 8PM",
            openHour    = 9,
            closeHour   = 20,
            location    = "SM Seaside, Cebu City",
            minOrder    = "₱500",
            branches    = "SM Seaside • Mactan"
        ),
        "Robinsons" to StoreInfo(
            name        = "Robinsons Supermarket",
            emoji       = "🏬",
            type        = "Supermarket",
            color       = "#1565C0",
            description = "Fresh produce & everyday essentials",
            hours       = "9AM – 9PM",
            openHour    = 9,
            closeHour   = 21,
            location    = "Robinsons Galleria, Cebu",
            minOrder    = "₱200",
            branches    = "Galleria • Fuente • Mandaue"
        ),
        "Watsons" to StoreInfo(
            name        = "Watsons",
            emoji       = "💊",
            type        = "Health & Beauty",
            color       = "#E91E63",
            description = "Health, beauty & personal care",
            hours       = "10AM – 9PM",
            openHour    = 10,
            closeHour   = 21,
            location    = "SM City Cebu",
            minOrder    = "₱150",
            branches    = "SM City • Ayala • IT Park"
        ),
        "Landmark" to StoreInfo(
            name        = "Landmark",
            emoji       = "🏢",
            type        = "Department Store",
            color       = "#6A1B9A",
            description = "Everything from groceries to lifestyle",
            hours       = "10AM – 9PM",
            openHour    = 10,
            closeHour   = 21,
            location    = "Trinoma Mall, Cebu",
            minOrder    = "₱300",
            branches    = "Trinoma • Cebu Business Park"
        ),
        "AllDay" to StoreInfo(
            name        = "AllDay Supermarket",
            emoji       = "🛍️",
            type        = "Supermarket",
            color       = "#00695C",
            description = "Quality products at everyday low prices",
            hours       = "8AM – 10PM",
            openHour    = 8,
            closeHour   = 22,
            location    = "Ayala Center, Cebu City",
            minOrder    = "₱200",
            branches    = "Ayala • Banilad • Mandaue"
        )
    )

    private val storeProducts = mapOf(
        "S&R" to listOf(
            Product("Eggs 12pcs",         "₱120.00", "🥚", "S&R"),
            Product("Rice 10kg",          "₱550.00", "🍚", "S&R"),
            Product("Dog Food 1kg",       "₱189.00", "🐕", "S&R"),
            Product("Cat Food 500g",      "₱145.00", "🐈", "S&R"),
            Product("Baby Diapers 20s",   "₱299.00", "👶", "S&R"),
            Product("Dog Treats 200g",    "₱99.00",  "🦴", "S&R"),
            Product("Baby Formula",       "₱799.00", "🍼", "S&R"),
            Product("Baby Cereal",        "₱125.00", "🥣", "S&R"),
            Product("Instant Noodles",    "₱12.00",  "🍜", "S&R"),
            Product("Canned Sardines",    "₱35.00",  "🐟", "S&R"),
            Product("Laundry Detergent",  "₱220.00", "🫧", "S&R"),
            Product("Dishwashing Liquid", "₱89.00",  "🍶", "S&R")
        ),
        "Robinsons" to listOf(
            Product("Fresh Milk 1L",      "₱89.00",  "🥛", "Robinsons"),
            Product("Chicken Breast",     "₱180.00", "🍗", "Robinsons"),
            Product("Pandesal 10pcs",     "₱45.00",  "🍞", "Robinsons"),
            Product("Ensaymada 6pcs",     "₱85.00",  "🥐", "Robinsons"),
            Product("Baby Wipes 80s",     "₱149.00", "🧻", "Robinsons"),
            Product("Pet Shampoo",        "₱125.00", "🛁", "Robinsons"),
            Product("Muffin 4pcs",        "₱99.00",  "🧁", "Robinsons"),
            Product("Banana Bread",       "₱185.00", "🍌", "Robinsons"),
            Product("RC Car",             "₱799.00", "🚗", "Robinsons"),
            Product("Board Game",         "₱499.00", "🎲", "Robinsons"),
            Product("Atomic Habits",      "₱399.00", "📘", "Robinsons"),
            Product("Cat Litter 5L",      "₱199.00", "🪣", "Robinsons")
        ),
        "Watsons" to listOf(
            Product("Paracetamol 500mg",  "₱8.00",   "💊", "Watsons"),
            Product("Vitamin C 500mg",    "₱15.00",  "🍊", "Watsons"),
            Product("Biogesic 10s",       "₱45.00",  "💊", "Watsons"),
            Product("Alaxan FR",          "₱65.00",  "💊", "Watsons"),
            Product("Betadine 60ml",      "₱89.00",  "🧴", "Watsons"),
            Product("Band-Aid 10s",       "₱55.00",  "🩹", "Watsons"),
            Product("Shampoo 200ml",      "₱199.00", "🧴", "Watsons"),
            Product("Face Wash 100ml",    "₱149.00", "🧼", "Watsons"),
            Product("Sunscreen SPF50",    "₱299.00", "☀️", "Watsons"),
            Product("Lipstick",           "₱350.00", "💄", "Watsons"),
            Product("Moisturizer 50ml",   "₱249.00", "🧴", "Watsons"),
            Product("Baby Shampoo",       "₱189.00", "🧴", "Watsons")
        ),
        "Landmark" to listOf(
            Product("Rice 5kg",           "₱285.00", "🍚", "Landmark"),
            Product("Chocolate Cake",     "₱399.00", "🎂", "Landmark"),
            Product("Croissant 4pcs",     "₱120.00", "🥐", "Landmark"),
            Product("Cheesecake Slice",   "₱149.00", "🍰", "Landmark"),
            Product("LEGO Classic",       "₱899.00", "🧱", "Landmark"),
            Product("Barbie Doll",        "₱599.00", "👧", "Landmark"),
            Product("Action Figure",      "₱349.00", "🦸", "Landmark"),
            Product("Puzzle 500pcs",      "₱399.00", "🧩", "Landmark"),
            Product("Harry Potter Vol.1", "₱499.00", "📖", "Landmark"),
            Product("Rich Dad Poor Dad",  "₱349.00", "📗", "Landmark"),
            Product("Recipe Book",        "₱299.00", "👨‍🍳", "Landmark"),
            Product("Play-Doh Set",       "₱249.00", "🎨", "Landmark")
        ),
        "AllDay" to listOf(
            Product("Cooking Oil 1L",     "₱95.00",  "🫙", "AllDay"),
            Product("Canned Tuna",        "₱45.00",  "🐟", "AllDay"),
            Product("Bread Loaf",         "₱65.00",  "🍞", "AllDay"),
            Product("Donuts 6pcs",        "₱155.00", "🍩", "AllDay"),
            Product("Pet Collar",         "₱75.00",  "🐾", "AllDay"),
            Product("Stuffed Bear",       "₱299.00", "🧸", "AllDay"),
            Product("Coloring Book",      "₱99.00",  "🎨", "AllDay"),
            Product("Comic Book",         "₱129.00", "💬", "AllDay"),
            Product("Baby Powder",        "₱99.00",  "✨", "AllDay"),
            Product("Toothpaste 150g",    "₱75.00",  "🦷", "AllDay"),
            Product("Hand Soap 250ml",    "₱65.00",  "🧼", "AllDay"),
            Product("Tissue 10s",         "₱55.00",  "🧻", "AllDay")
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_store)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.storeMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val storeName = intent.getStringExtra("STORE_NAME") ?: "S&R"
        val info      = storeInfoMap[storeName] ?: storeInfoMap["S&R"]!!
        val products  = storeProducts[storeName] ?: emptyList()

        // Apply color
        findViewById<LinearLayout>(R.id.storeHeader).setBackgroundColor(Color.parseColor(info.color))
        findViewById<LinearLayout>(R.id.storeCartBar).setBackgroundColor(Color.parseColor(info.color))

        // Set basic info
        findViewById<TextView>(R.id.tvStoreName).text     = storeName
        findViewById<TextView>(R.id.tvStoreEmoji).text    = info.emoji
        findViewById<TextView>(R.id.tvStoreFullName).text = info.name
        findViewById<TextView>(R.id.tvStoreType).text     = "${info.type} • ${info.description}"
        findViewById<TextView>(R.id.tvStoreHours).text    = info.hours
        findViewById<TextView>(R.id.tvStoreLocation).text = info.location
        findViewById<TextView>(R.id.tvStoreMinOrder).text = info.minOrder

        // ── Open / Closed logic ───────────────────────────────────
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val isOpen      = currentHour >= info.openHour && currentHour < info.closeHour
        val statusView  = findViewById<TextView>(R.id.tvStoreStatus)

        if (isOpen) {
            statusView.text      = "● OPEN"
            statusView.setTextColor(Color.parseColor("#00E676"))
        } else {
            statusView.text      = "● CLOSED"
            statusView.setTextColor(Color.parseColor("#FF5252"))
        }

        // Back button
        findViewById<ImageView>(R.id.btnBackStore).setOnClickListener { finish() }

        // Cart icon
        findViewById<TextView>(R.id.tvStoreCart).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        // Cart bar
        findViewById<LinearLayout>(R.id.storeCartBar).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        updateCartBar(info.color)
        buildProductGrid(products, info.color)
    }

    override fun onResume() {
        super.onResume()
        val storeName = intent.getStringExtra("STORE_NAME") ?: "S&R"
        val color = storeInfoMap[storeName]?.color ?: "#C62828"
        updateCartBar(color)
    }

    private fun updateCartBar(color: String) {
        val count    = CartManager.getCount()
        val cartBar  = findViewById<LinearLayout>(R.id.storeCartBar)
        val summary  = findViewById<TextView>(R.id.tvStoreCartSummary)
        val cartIcon = findViewById<TextView>(R.id.tvStoreCart)

        cartIcon.text = if (count > 0) "🛒 $count" else "🛒"
        if (count > 0) {
            cartBar.visibility = View.VISIBLE
            cartBar.setBackgroundColor(Color.parseColor(color))
            summary.text = "$count item(s) • ₱${"%.2f".format(CartManager.getTotal())}"
        } else {
            cartBar.visibility = View.GONE
        }
    }

    private fun buildProductGrid(products: List<Product>, color: String) {
        val grid = findViewById<LinearLayout>(R.id.storeProductGrid)
        grid.removeAllViews()

        // Branches info label
        val storeName = intent.getStringExtra("STORE_NAME") ?: "S&R"
        val info = storeInfoMap[storeName]!!

        val branchLabel = TextView(this)
        branchLabel.text = "📍 Branches: ${info.branches}"
        branchLabel.textSize = 12f
        branchLabel.setTextColor(Color.parseColor("#666666"))
        branchLabel.setBackgroundResource(R.drawable.info_card_bg)
        branchLabel.setPadding(dp(14), dp(10), dp(14), dp(10))
        branchLabel.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(16) }
        grid.addView(branchLabel)

        // Section label
        val label = TextView(this)
        label.text = "ALL PRODUCTS"
        label.textSize = 11f
        label.setTextColor(Color.parseColor("#888888"))
        label.typeface = Typeface.DEFAULT_BOLD
        label.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(12) }
        grid.addView(label)

        for (i in products.indices step 2) {
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }

            row.addView(createProductCard(products[i], color))

            if (i + 1 < products.size) {
                val space = View(this)
                space.layoutParams = LinearLayout.LayoutParams(dp(12), 1)
                row.addView(space)
                row.addView(createProductCard(products[i + 1], color))
            } else {
                val placeholder = View(this)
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
        card.setBackgroundResource(R.drawable.info_card_bg)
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
        name.typeface = Typeface.DEFAULT_BOLD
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
        price.typeface = Typeface.DEFAULT_BOLD
        price.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        bottomRow.addView(price)

        val addBtn = TextView(this)
        addBtn.text = "+"
        addBtn.textSize = 18f
        addBtn.setTextColor(Color.WHITE)
        addBtn.typeface = Typeface.DEFAULT_BOLD
        addBtn.gravity = Gravity.CENTER
        addBtn.setBackgroundResource(R.drawable.add_btn_bg)
        addBtn.layoutParams = LinearLayout.LayoutParams(dp(32), dp(32))
        addBtn.setPadding(0, 0, 0, dp(2))
        addBtn.setOnClickListener {
            CartManager.addItem(product)
            updateCartBar(color)
            Toast.makeText(this, "${product.name} added! 🛒", Toast.LENGTH_SHORT).show()
        }

        bottomRow.addView(addBtn)
        card.addView(bottomRow)
        return card
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}