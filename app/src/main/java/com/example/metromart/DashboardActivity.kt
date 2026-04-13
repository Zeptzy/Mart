package com.example.metromart

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class DashboardActivity : AppCompatActivity() {

    private var userEmail = "Guest"

    // ── All searchable data ───────────────────────────────────────
    data class SearchResult(
        val title: String,
        val subtitle: String,
        val emoji: String,
        val type: String,
        val category: String = ""
    )

    private val allData = listOf(
        SearchResult("Groceries",  "Browse all grocery items",    "🛒", "category"),
        SearchResult("Medicine",   "Health & wellness products",  "💊", "category"),
        SearchResult("Beauty",     "Skincare & cosmetics",        "💄", "category"),
        SearchResult("Pets",       "Pet food & accessories",      "🐾", "category"),
        SearchResult("Baby",       "Baby essentials",             "🍼", "category"),
        SearchResult("Bakery",     "Fresh baked goods",           "🍞", "category"),
        SearchResult("Toys",       "Kids toys & games",           "🧸", "category"),
        SearchResult("Books",      "Books & stationery",          "📚", "category"),
        SearchResult("S&R",        "Supermarket",                 "🏪", "store"),
        SearchResult("Robinsons",  "Supermarket",                 "🏬", "store"),
        SearchResult("Watsons",    "Health & Beauty",             "💊", "store"),
        SearchResult("Landmark",   "Department Store",            "🏢", "store"),
        SearchResult("AllDay",     "Supermarket",                 "🛍️", "store"),
        SearchResult("Fresh Milk 1L",     "₱89.00 • Robinsons",  "🥛", "product", "Groceries"),
        SearchResult("Eggs 12pcs",        "₱120.00 • S&R",       "🥚", "product", "Groceries"),
        SearchResult("Rice 5kg",          "₱285.00 • Landmark",  "🍚", "product", "Groceries"),
        SearchResult("Cooking Oil 1L",    "₱95.00 • AllDay",     "🫙", "product", "Groceries"),
        SearchResult("Chicken Breast",    "₱180.00 • Robinsons", "🍗", "product", "Groceries"),
        SearchResult("Instant Noodles",   "₱12.00 • S&R",        "🍜", "product", "Groceries"),
        SearchResult("Canned Tuna",       "₱45.00 • AllDay",     "🐟", "product", "Groceries"),
        SearchResult("Bread Loaf",        "₱65.00 • Landmark",   "🍞", "product", "Groceries"),
        SearchResult("Paracetamol 500mg", "₱8.00 • Watsons",     "💊", "product", "Medicine"),
        SearchResult("Vitamin C 500mg",   "₱15.00 • Watsons",    "🍊", "product", "Medicine"),
        SearchResult("Biogesic 10s",      "₱45.00 • Watsons",    "💊", "product", "Medicine"),
        SearchResult("Alaxan FR",         "₱65.00 • Watsons",    "💊", "product", "Medicine"),
        SearchResult("Betadine 60ml",     "₱89.00 • Watsons",    "🧴", "product", "Medicine"),
        SearchResult("Band-Aid 10s",      "₱55.00 • Watsons",    "🩹", "product", "Medicine"),
        SearchResult("Shampoo 200ml",     "₱199.00 • Watsons",   "🧴", "product", "Beauty"),
        SearchResult("Face Wash 100ml",   "₱149.00 • Watsons",   "🧼", "product", "Beauty"),
        SearchResult("Sunscreen SPF50",   "₱299.00 • Watsons",   "☀️", "product", "Beauty"),
        SearchResult("Lipstick",          "₱350.00 • Watsons",   "💄", "product", "Beauty"),
        SearchResult("Moisturizer 50ml",  "₱249.00 • Watsons",   "🧴", "product", "Beauty"),
        SearchResult("Perfume 50ml",      "₱599.00 • Watsons",   "🌸", "product", "Beauty"),
        SearchResult("Dog Food 1kg",      "₱189.00 • S&R",       "🐕", "product", "Pets"),
        SearchResult("Cat Food 500g",     "₱145.00 • S&R",       "🐈", "product", "Pets"),
        SearchResult("Pet Shampoo",       "₱125.00 • Robinsons", "🛁", "product", "Pets"),
        SearchResult("Dog Treats 200g",   "₱99.00 • S&R",        "🦴", "product", "Pets"),
        SearchResult("Cat Litter 5L",     "₱199.00 • Robinsons", "🪣", "product", "Pets"),
        SearchResult("Baby Diapers 20s",  "₱299.00 • S&R",       "👶", "product", "Baby"),
        SearchResult("Baby Wipes 80s",    "₱149.00 • Robinsons", "🧻", "product", "Baby"),
        SearchResult("Baby Formula",      "₱799.00 • S&R",       "🍼", "product", "Baby"),
        SearchResult("Baby Shampoo",      "₱189.00 • Watsons",   "🧴", "product", "Baby"),
        SearchResult("Pandesal 10pcs",    "₱45.00 • Robinsons",  "🍞", "product", "Bakery"),
        SearchResult("Ensaymada 6pcs",    "₱85.00 • Robinsons",  "🥐", "product", "Bakery"),
        SearchResult("Chocolate Cake",    "₱399.00 • Landmark",  "🎂", "product", "Bakery"),
        SearchResult("Donuts 6pcs",       "₱155.00 • AllDay",    "🍩", "product", "Bakery"),
        SearchResult("LEGO Classic",      "₱899.00 • Landmark",  "🧱", "product", "Toys"),
        SearchResult("Barbie Doll",       "₱599.00 • Landmark",  "👧", "product", "Toys"),
        SearchResult("RC Car",            "₱799.00 • Robinsons", "🚗", "product", "Toys"),
        SearchResult("Board Game",        "₱499.00 • Robinsons", "🎲", "product", "Toys"),
        SearchResult("Puzzle 500pcs",     "₱399.00 • Robinsons", "🧩", "product", "Toys"),
        SearchResult("Harry Potter Vol.1","₱499.00 • Landmark",  "📖", "product", "Books"),
        SearchResult("Rich Dad Poor Dad", "₱349.00 • Landmark",  "📗", "product", "Books"),
        SearchResult("Atomic Habits",     "₱399.00 • Robinsons", "📘", "product", "Books"),
        SearchResult("Coloring Book",     "₱99.00 • AllDay",     "🎨", "product", "Books")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.dashboardMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        userEmail = intent.getStringExtra("USER_EMAIL") ?: "Guest"

        // ── Load delivery address from SharedPreferences ──────────
        loadDeliveryAddress()

        setupSearch()
        setupButtons()
        updateCartBadge()
    }

    override fun onResume() {
        super.onResume()
        // ── Refresh address every time user returns to dashboard ──
        loadDeliveryAddress()
        updateCartBadge()
    }

    // ── Load and display the saved delivery address ───────────────
    private fun loadDeliveryAddress() {
        val prefs   = getSharedPreferences("MetromartUser", MODE_PRIVATE)
        val address = prefs.getString("USER_ADDRESS", "") ?: ""
        val tvDeliverTo = findViewById<TextView>(R.id.tvDeliverTo)

        if (address.isNotEmpty()) {
            tvDeliverTo.text = address
        } else {
            tvDeliverTo.text = "Set delivery address"
        }
    }

    private fun setupSearch() {
        val etSearch        = findViewById<EditText>(R.id.etSearch)
        val btnClearSearch  = findViewById<TextView>(R.id.btnClearSearch)
        val searchResults   = findViewById<LinearLayout>(R.id.searchResultsContainer)
        val dashboardScroll = findViewById<ScrollView>(R.id.dashboardScrollView)

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.isEmpty()) {
                    searchResults.visibility   = View.GONE
                    dashboardScroll.visibility = View.VISIBLE
                    btnClearSearch.visibility  = View.GONE
                } else {
                    searchResults.visibility   = View.VISIBLE
                    dashboardScroll.visibility = View.GONE
                    btnClearSearch.visibility  = View.VISIBLE
                    performSearch(query)
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(etSearch.windowToken, 0)
                true
            } else false
        }

        btnClearSearch.setOnClickListener {
            etSearch.setText("")
            etSearch.clearFocus()
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(etSearch.windowToken, 0)
        }
    }

    private fun performSearch(query: String) {
        val results = allData.filter {
            it.title.contains(query, ignoreCase = true) ||
                    it.subtitle.contains(query, ignoreCase = true) ||
                    it.type.contains(query, ignoreCase = true) ||
                    it.category.contains(query, ignoreCase = true)
        }

        val tvResultsLabel   = findViewById<TextView>(R.id.tvResultsLabel)
        val tvResultCount    = findViewById<TextView>(R.id.tvResultCount)
        val noResultsView    = findViewById<LinearLayout>(R.id.noResultsView)
        val tvNoResultsQuery = findViewById<TextView>(R.id.tvNoResultsQuery)
        val searchScrollView = findViewById<ScrollView>(R.id.searchScrollView)
        val resultsList      = findViewById<LinearLayout>(R.id.searchResultsList)

        tvResultsLabel.text = "Results for \"$query\""
        tvResultCount.text  = "${results.size} found"
        resultsList.removeAllViews()

        if (results.isEmpty()) {
            noResultsView.visibility    = View.VISIBLE
            searchScrollView.visibility = View.GONE
            tvNoResultsQuery.text = "No results for \"$query\""
            return
        }

        noResultsView.visibility    = View.GONE
        searchScrollView.visibility = View.VISIBLE

        val categories = results.filter { it.type == "category" }
        val stores     = results.filter { it.type == "store" }
        val products   = results.filter { it.type == "product" }

        if (categories.isNotEmpty()) {
            resultsList.addView(makeSectionLabel("Categories"))
            categories.forEach { resultsList.addView(makeResultRow(it)) }
        }
        if (stores.isNotEmpty()) {
            resultsList.addView(makeSectionLabel("Stores"))
            stores.forEach { resultsList.addView(makeResultRow(it)) }
        }
        if (products.isNotEmpty()) {
            resultsList.addView(makeSectionLabel("Products"))
            products.forEach { resultsList.addView(makeResultRow(it)) }
        }
    }

    private fun makeSectionLabel(text: String): TextView {
        val tv = TextView(this)
        tv.text = text.uppercase()
        tv.textSize = 11f
        tv.setTextColor(Color.parseColor("#888888"))
        tv.typeface = Typeface.DEFAULT_BOLD
        tv.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin    = dp(12)
            bottomMargin = dp(6)
            leftMargin   = dp(4)
        }
        return tv
    }

    private fun makeResultRow(result: SearchResult): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setBackgroundResource(R.drawable.info_card_bg)
        row.setPadding(dp(12), dp(12), dp(12), dp(12))
        row.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(8) }
        row.isClickable = true
        row.isFocusable = true

        val emojiBg = when (result.type) {
            "category" -> R.drawable.icon_circle_green
            "store"    -> R.drawable.icon_circle_blue
            else       -> R.drawable.icon_circle_orange
        }
        val emoji = TextView(this)
        emoji.text = result.emoji
        emoji.textSize = 20f
        emoji.gravity = Gravity.CENTER
        emoji.setBackgroundResource(emojiBg)
        emoji.layoutParams = LinearLayout.LayoutParams(dp(44), dp(44)).apply { marginEnd = dp(12) }
        row.addView(emoji)

        val info = LinearLayout(this)
        info.orientation = LinearLayout.VERTICAL
        info.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

        val title = TextView(this)
        title.text = result.title
        title.textSize = 14f
        title.setTextColor(Color.parseColor("#1A1A1A"))
        title.typeface = Typeface.DEFAULT_BOLD
        info.addView(title)

        val subtitle = TextView(this)
        subtitle.text = result.subtitle
        subtitle.textSize = 12f
        subtitle.setTextColor(Color.parseColor("#888888"))
        info.addView(subtitle)

        row.addView(info)

        val typeBadge = TextView(this)
        typeBadge.text = result.type.replaceFirstChar { it.uppercase() }
        typeBadge.textSize = 10f
        typeBadge.setTextColor(Color.parseColor("#1A7C3E"))
        typeBadge.setBackgroundResource(R.drawable.category_bg_green)
        typeBadge.setPadding(dp(8), dp(3), dp(8), dp(3))
        row.addView(typeBadge)

        row.setOnClickListener {
            when (result.type) {
                "category" -> openCategory(result.title)
                "store"    -> openStore(result.title)
                "product"  -> openCategory(result.category)
            }
        }

        return row
    }

    private fun setupButtons() {
        // Profile
        findViewById<ImageView>(R.id.btnProfile).setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("USER_EMAIL", userEmail)
            startActivity(intent)
        }

        // Cart header
        findViewById<TextView>(R.id.btnCart).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        // Floating cart
        findViewById<TextView>(R.id.btnFloatingCart).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        // ── Tapping the address row opens Profile to edit ─────────
        findViewById<TextView>(R.id.tvDeliverTo).setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("USER_EMAIL", userEmail)
            startActivity(intent)
        }
        findViewById<TextView>(R.id.btnChangeAddress).setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("USER_EMAIL", userEmail)
            startActivity(intent)
        }

        // Categories
        mapOf(
            R.id.catGroceries to "Groceries",
            R.id.catMedicine  to "Medicine",
            R.id.catBeauty    to "Beauty",
            R.id.catPets      to "Pets",
            R.id.catBaby      to "Baby",
            R.id.catBakery    to "Bakery",
            R.id.catToys      to "Toys",
            R.id.catBooks     to "Books"
        ).forEach { (id, name) ->
            findViewById<LinearLayout>(id).setOnClickListener { openCategory(name) }
        }

        // Store cards
        mapOf(
            R.id.storeSR        to "S&R",
            R.id.storeRobinsons to "Robinsons",
            R.id.storeWatsons   to "Watsons",
            R.id.storeLandmark  to "Landmark",
            R.id.storeAllDay    to "AllDay"
        ).forEach { (id, name) ->
            findViewById<LinearLayout>(id).setOnClickListener { openStore(name) }
        }
    }

    private fun openCategory(name: String) {
        val intent = Intent(this, CategoryActivity::class.java)
        intent.putExtra("CATEGORY_NAME", name)
        startActivity(intent)
    }

    private fun openStore(name: String) {
        val intent = Intent(this, StoreActivity::class.java)
        intent.putExtra("STORE_NAME", name)
        startActivity(intent)
    }

    private fun updateCartBadge() {
        val count = CartManager.getCount()
        findViewById<TextView>(R.id.btnCart).text = if (count > 0) "🛒 $count" else "🛒"
        val floatingBtn = findViewById<TextView>(R.id.btnFloatingCart)
        floatingBtn.text = if (count > 0) "🛒  View Cart ($count)" else "🛒  Cart"
        floatingBtn.visibility = if (count > 0) View.VISIBLE else View.GONE
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}