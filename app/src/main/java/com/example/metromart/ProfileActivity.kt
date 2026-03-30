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

    private var userName = "Juan Dela Cruz"
    private var userEmail = "user@metromart.com"
    private var userPhone = "+63 912 345 6789"

    private val editProfileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            userName = data?.getStringExtra("UPDATED_NAME") ?: userName
            userEmail = data?.getStringExtra("UPDATED_EMAIL") ?: userEmail
            userPhone = data?.getStringExtra("UPDATED_PHONE") ?: userPhone

            // Save updated data to SharedPreferences
            val prefs: SharedPreferences = getSharedPreferences("MetromartUser", MODE_PRIVATE)
            prefs.edit()
                .putString("USER_NAME", userName)
                .putString("USER_EMAIL", userEmail)
                .putString("USER_PHONE", userPhone)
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
        val prefs: SharedPreferences = getSharedPreferences("MetromartUser", MODE_PRIVATE)
        val emailFromLogin = intent.getStringExtra("USER_EMAIL") ?: userEmail
        val savedEmail = prefs.getString("USER_EMAIL", null)

        if (savedEmail != null && emailFromLogin == savedEmail) {
            userName = prefs.getString("USER_NAME", userName) ?: userName
            userEmail = prefs.getString("USER_EMAIL", userEmail) ?: userEmail
            userPhone = prefs.getString("USER_PHONE", userPhone) ?: userPhone
        } else {
            userEmail = emailFromLogin
        }

        updateProfileUI()

        // Back button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Edit Profile row
        findViewById<LinearLayout>(R.id.btnEditProfile).setOnClickListener {
            val intent = Intent(this, EditProfileActivity::class.java)
            intent.putExtra("USER_NAME", userName)
            intent.putExtra("USER_EMAIL", userEmail)
            intent.putExtra("USER_PHONE", userPhone)
            editProfileLauncher.launch(intent)
        }

        // Change Password row
        findViewById<LinearLayout>(R.id.btnChangePassword).setOnClickListener {
            val intent = Intent(this, ChangePasswordActivity::class.java)
            startActivity(intent)
        }

        // Logout row
        findViewById<LinearLayout>(R.id.btnLogout).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun updateProfileUI() {
        findViewById<TextView>(R.id.tvName).text = userName
        findViewById<TextView>(R.id.tvProfileEmail).text = userEmail
        findViewById<TextView>(R.id.tvPhone).text = userPhone
        findViewById<TextView>(R.id.tvProfileName).text = userName
        findViewById<TextView>(R.id.tvAvatar).text = userName.first().uppercaseChar().toString()
    }
}