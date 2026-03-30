package com.example.metromart

import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class ChangePasswordActivity : AppCompatActivity() {

    // This must match the current password in MainActivity
    private val currentTestPassword = "metromart123"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_change_password)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.changePasswordMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Views
        val currentPasswordLayout = findViewById<TextInputLayout>(R.id.currentPasswordLayout)
        val newPasswordLayout = findViewById<TextInputLayout>(R.id.newPasswordLayout)
        val confirmNewPasswordLayout = findViewById<TextInputLayout>(R.id.confirmNewPasswordLayout)

        val etCurrentPassword = findViewById<TextInputEditText>(R.id.etCurrentPassword)
        val etNewPassword = findViewById<TextInputEditText>(R.id.etNewPassword)
        val etConfirmNewPassword = findViewById<TextInputEditText>(R.id.etConfirmNewPassword)

        val btnSavePassword = findViewById<MaterialButton>(R.id.btnSavePassword)
        val btnBackCP = findViewById<ImageView>(R.id.btnBackCP)

        // Back button
        btnBackCP.setOnClickListener {
            finish()
        }

        // Save button
        btnSavePassword.setOnClickListener {
            val currentPassword = etCurrentPassword.text.toString().trim()
            val newPassword = etNewPassword.text.toString().trim()
            val confirmNewPassword = etConfirmNewPassword.text.toString().trim()

            // Clear previous errors
            currentPasswordLayout.error = null
            newPasswordLayout.error = null
            confirmNewPasswordLayout.error = null

            // Validation
            if (currentPassword.isEmpty()) {
                currentPasswordLayout.error = "Please enter your current password"
                return@setOnClickListener
            }
            if (currentPassword != currentTestPassword) {
                currentPasswordLayout.error = "Current password is incorrect"
                return@setOnClickListener
            }
            if (newPassword.isEmpty()) {
                newPasswordLayout.error = "Please enter a new password"
                return@setOnClickListener
            }
            if (newPassword.length < 6) {
                newPasswordLayout.error = "Password must be at least 6 characters"
                return@setOnClickListener
            }
            if (newPassword == currentPassword) {
                newPasswordLayout.error = "New password must be different from current password"
                return@setOnClickListener
            }
            if (confirmNewPassword.isEmpty()) {
                confirmNewPasswordLayout.error = "Please confirm your new password"
                return@setOnClickListener
            }
            if (newPassword != confirmNewPassword) {
                confirmNewPasswordLayout.error = "Passwords do not match"
                return@setOnClickListener
            }

            // Success
            Toast.makeText(
                this,
                "Password changed successfully! 🎉",
                Toast.LENGTH_LONG
            ).show()

            finish() // go back to Profile
        }
    }
}