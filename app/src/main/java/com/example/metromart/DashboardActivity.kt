package com.example.metromart

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class DashboardActivity : AppCompatActivity() {

    private var userEmail = "Guest"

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

        // Profile icon
        findViewById<ImageView>(R.id.btnProfile).setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("USER_EMAIL", userEmail)
            startActivity(intent)
        }

        // Cart icon (header)
        findViewById<TextView>(R.id.btnCart).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        // Floating cart button
        findViewById<TextView>(R.id.btnFloatingCart).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        // Category tiles
        val categories = mapOf(
            R.id.catGroceries to "Groceries",
            R.id.catMedicine  to "Medicine",
            R.id.catBeauty    to "Beauty",
            R.id.catPets      to "Pets",
            R.id.catBaby      to "Baby",
            R.id.catBakery    to "Bakery",
            R.id.catToys      to "Toys",
            R.id.catBooks     to "Books"
        )

        categories.forEach { (id, name) ->
            findViewById<LinearLayout>(id).setOnClickListener {
                val intent = Intent(this, CategoryActivity::class.java)
                intent.putExtra("CATEGORY_NAME", name)
                startActivity(intent)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateCartBadge()
    }

    private fun updateCartBadge() {
        val count = CartManager.getCount()
        val cartBtn = findViewById<TextView>(R.id.btnCart)
        cartBtn.text = if (count > 0) "🛒 $count" else "🛒"

        val floatingBtn = findViewById<TextView>(R.id.btnFloatingCart)
        floatingBtn.text = if (count > 0) "🛒  View Cart ($count)" else "🛒  Cart"
        floatingBtn.visibility = if (count > 0) android.view.View.VISIBLE else android.view.View.GONE
    }
}