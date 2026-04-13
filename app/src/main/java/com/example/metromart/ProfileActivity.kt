package com.example.metromart

import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ProfileActivity : AppCompatActivity() {

    private var userName    = "Juan Dela Cruz"
    private var userEmail   = "user@metromart.com"
    private var userPhone   = "+63 912 345 6789"
    private var userAddress = "Not set"

    private val editProfileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            userName    = data?.getStringExtra("UPDATED_NAME")    ?: userName
            userEmail   = data?.getStringExtra("UPDATED_EMAIL")   ?: userEmail
            userPhone   = data?.getStringExtra("UPDATED_PHONE")   ?: userPhone
            userAddress = data?.getStringExtra("UPDATED_ADDRESS") ?: userAddress

            val prefs = getSharedPreferences("MetromartUser", MODE_PRIVATE)
            prefs.edit()
                .putString("USER_NAME",    userName)
                .putString("USER_EMAIL",   userEmail)
                .putString("USER_PHONE",   userPhone)
                .putString("USER_ADDRESS", userAddress)
                .apply()

            updateProfileUI()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profileMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Load from SharedPreferences
        val prefs          = getSharedPreferences("MetromartUser", MODE_PRIVATE)
        val emailFromLogin = intent.getStringExtra("USER_EMAIL") ?: userEmail
        val savedEmail     = prefs.getString("USER_EMAIL", null)

        if (savedEmail != null && emailFromLogin == savedEmail) {
            userName    = prefs.getString("USER_NAME",    userName)    ?: userName
            userEmail   = prefs.getString("USER_EMAIL",   userEmail)   ?: userEmail
            userPhone   = prefs.getString("USER_PHONE",   userPhone)   ?: userPhone
            userAddress = prefs.getString("USER_ADDRESS", userAddress) ?: userAddress
        } else {
            userEmail = emailFromLogin
        }

        updateProfileUI()

        // Back
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        // Edit Profile
        findViewById<LinearLayout>(R.id.btnEditProfile).setOnClickListener {
            val intent = Intent(this, EditProfileActivity::class.java)
            intent.putExtra("USER_NAME",    userName)
            intent.putExtra("USER_EMAIL",   userEmail)
            intent.putExtra("USER_PHONE",   userPhone)
            intent.putExtra("USER_ADDRESS", userAddress)
            editProfileLauncher.launch(intent)
        }

        // Change Password
        findViewById<LinearLayout>(R.id.btnChangePassword).setOnClickListener {
            startActivity(Intent(this, ChangePasswordActivity::class.java))
        }

        // ✅ My Orders — now opens MyOrdersActivity
        findViewById<LinearLayout>(R.id.btnMyOrders).setOnClickListener {
            startActivity(Intent(this, MyOrdersActivity::class.java))
        }

        // Logout
        findViewById<LinearLayout>(R.id.btnLogout).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        updateOrdersBadge()
    }

    private fun updateProfileUI() {
        findViewById<TextView>(R.id.tvName).text         = userName
        findViewById<TextView>(R.id.tvProfileEmail).text = userEmail
        findViewById<TextView>(R.id.tvPhone).text        = userPhone
        findViewById<TextView>(R.id.tvAddress).text      = userAddress
        findViewById<TextView>(R.id.tvProfileName).text  = userName
        findViewById<TextView>(R.id.tvAvatar).text       = userName.first().uppercaseChar().toString()
        updateOrdersBadge()
    }

    private fun updateOrdersBadge() {
        val count = OrderManager.getOrders().size
        // Update the My Orders row subtitle if orders exist
        val btn = findViewById<LinearLayout>(R.id.btnMyOrders)
        val children = (0 until btn.childCount).map { btn.getChildAt(it) }
        children.filterIsInstance<TextView>().firstOrNull {
            it.text.toString().contains("Order") || it.text.toString() == "My Orders"
        }
        // Badge shown in the arrow area
        if (count > 0) {
            // find the arrow TextView and update
            children.filterIsInstance<TextView>().lastOrNull()?.text = "$count ›"
        }
    }
}