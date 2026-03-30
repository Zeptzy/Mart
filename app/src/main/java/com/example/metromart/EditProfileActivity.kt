package com.example.metromart

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class EditProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.editProfileMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Get current data passed from ProfileActivity
        val currentName = intent.getStringExtra("USER_NAME") ?: "Juan Dela Cruz"
        val currentEmail = intent.getStringExtra("USER_EMAIL") ?: "user@metromart.com"
        val currentPhone = intent.getStringExtra("USER_PHONE") ?: "+63 912 345 6789"

        // Views
        val editNameLayout = findViewById<TextInputLayout>(R.id.editNameLayout)
        val editEmailLayout = findViewById<TextInputLayout>(R.id.editEmailLayout)
        val editPhoneLayout = findViewById<TextInputLayout>(R.id.editPhoneLayout)

        val etEditName = findViewById<TextInputEditText>(R.id.etEditName)
        val etEditEmail = findViewById<TextInputEditText>(R.id.etEditEmail)
        val etEditPhone = findViewById<TextInputEditText>(R.id.etEditPhone)
        val tvEditAvatar = findViewById<TextView>(R.id.tvEditAvatar)

        // Pre-fill fields with current data
        etEditName.setText(currentName)
        etEditEmail.setText(currentEmail)
        etEditPhone.setText(currentPhone)
        tvEditAvatar.text = currentName.first().uppercaseChar().toString()

        // Back button
        findViewById<ImageView>(R.id.btnBackEP).setOnClickListener {
            finish()
        }

        // Save button
        findViewById<MaterialButton>(R.id.btnSaveProfile).setOnClickListener {
            val newName = etEditName.text.toString().trim()
            val newEmail = etEditEmail.text.toString().trim()
            val newPhone = etEditPhone.text.toString().trim()

            // Clear errors
            editNameLayout.error = null
            editEmailLayout.error = null
            editPhoneLayout.error = null

            // Validation
            if (newName.isEmpty()) {
                editNameLayout.error = "Please enter your full name"
                return@setOnClickListener
            }
            if (newEmail.isEmpty()) {
                editEmailLayout.error = "Please enter your email"
                return@setOnClickListener
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
                editEmailLayout.error = "Please enter a valid email"
                return@setOnClickListener
            }
            if (newPhone.isEmpty()) {
                editPhoneLayout.error = "Please enter your phone number"
                return@setOnClickListener
            }
            if (newPhone.length < 10) {
                editPhoneLayout.error = "Please enter a valid phone number"
                return@setOnClickListener
            }

            // Send updated data back to ProfileActivity
            val resultIntent = Intent()
            resultIntent.putExtra("UPDATED_NAME", newName)
            resultIntent.putExtra("UPDATED_EMAIL", newEmail)
            resultIntent.putExtra("UPDATED_PHONE", newPhone)
            setResult(Activity.RESULT_OK, resultIntent)

            Toast.makeText(this, "Profile updated successfully! ✅", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}