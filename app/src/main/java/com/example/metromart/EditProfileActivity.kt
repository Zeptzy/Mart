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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class EditProfileActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.editProfileMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ── Firebase ──────────────────────────────────────────────
        db   = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // ── Pre-fill from intent ──────────────────────────────────
        val currentName    = intent.getStringExtra("USER_NAME")    ?: ""
        val currentEmail   = intent.getStringExtra("USER_EMAIL")   ?: ""
        val currentPhone   = intent.getStringExtra("USER_PHONE")   ?: ""
        val currentAddress = intent.getStringExtra("USER_ADDRESS") ?: ""

        val editNameLayout    = findViewById<TextInputLayout>(R.id.editNameLayout)
        val editEmailLayout   = findViewById<TextInputLayout>(R.id.editEmailLayout)
        val editPhoneLayout   = findViewById<TextInputLayout>(R.id.editPhoneLayout)
        val editAddressLayout = findViewById<TextInputLayout>(R.id.editAddressLayout)

        val etEditName    = findViewById<TextInputEditText>(R.id.etEditName)
        val etEditEmail   = findViewById<TextInputEditText>(R.id.etEditEmail)
        val etEditPhone   = findViewById<TextInputEditText>(R.id.etEditPhone)
        val etEditAddress = findViewById<TextInputEditText>(R.id.etEditAddress)
        val tvEditAvatar  = findViewById<TextView>(R.id.tvEditAvatar)
        val btnSave       = findViewById<MaterialButton>(R.id.btnSaveProfile)

        etEditName.setText(currentName)
        etEditEmail.setText(currentEmail)
        etEditPhone.setText(currentPhone)
        etEditAddress.setText(currentAddress)
        tvEditAvatar.text = if (currentName.isNotEmpty()) currentName.first().uppercaseChar().toString() else "U"

        findViewById<ImageView>(R.id.btnBackEP).setOnClickListener { finish() }

        // ── Save Button ───────────────────────────────────────────
        btnSave.setOnClickListener {
            val newName    = etEditName.text.toString().trim()
            val newEmail   = etEditEmail.text.toString().trim()
            val newPhone   = etEditPhone.text.toString().trim()
            val newAddress = etEditAddress.text.toString().trim()

            editNameLayout.error    = null
            editEmailLayout.error   = null
            editPhoneLayout.error   = null
            editAddressLayout.error = null

            // ── Validation ────────────────────────────────────────
            if (newName.isEmpty())  { editNameLayout.error  = "Please enter your full name";     return@setOnClickListener }
            if (newEmail.isEmpty()) { editEmailLayout.error = "Please enter your email";          return@setOnClickListener }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) { editEmailLayout.error = "Invalid email format"; return@setOnClickListener }
            if (newPhone.isEmpty()) { editPhoneLayout.error = "Please enter your phone number";   return@setOnClickListener }
            if (newPhone.length < 10) { editPhoneLayout.error = "Please enter a valid phone number"; return@setOnClickListener }

            // ── Disable button while saving ───────────────────────
            btnSave.isEnabled = false
            btnSave.text      = "Saving..."

            val uid = auth.currentUser?.uid

            if (uid != null) {
                // ── Save to Firestore ──────────────────────────────
                val updatedData = mapOf(
                    "name"    to newName,
                    "email"   to newEmail,
                    "phone"   to newPhone,
                    "address" to newAddress
                )

                db.collection("users").document(uid)
                    .update(updatedData)
                    .addOnSuccessListener {
                        // ── Also save to SharedPreferences ─────────
                        saveToPrefsAndFinish(newName, newEmail, newPhone, newAddress)
                    }
                    .addOnFailureListener { e ->
                        // If document doesn't exist yet, use set() instead
                        db.collection("users").document(uid)
                            .set(updatedData)
                            .addOnSuccessListener {
                                saveToPrefsAndFinish(newName, newEmail, newPhone, newAddress)
                            }
                            .addOnFailureListener {
                                btnSave.isEnabled = true
                                btnSave.text      = "Save Changes"
                                Toast.makeText(this, "Failed to save. Check your connection. ❌", Toast.LENGTH_SHORT).show()
                            }
                    }
            } else {
                // ── No Firebase user — save to SharedPreferences only
                saveToPrefsAndFinish(newName, newEmail, newPhone, newAddress)
            }
        }
    }

    // ── Save to SharedPreferences + send result back ──────────────
    private fun saveToPrefsAndFinish(name: String, email: String, phone: String, address: String) {
        val prefs = getSharedPreferences("MetromartUser", MODE_PRIVATE)
        prefs.edit()
            .putString("USER_NAME",    name)
            .putString("USER_EMAIL",   email)
            .putString("USER_PHONE",   phone)
            .putString("USER_ADDRESS", address)
            .apply()

        val resultIntent = Intent()
        resultIntent.putExtra("UPDATED_NAME",    name)
        resultIntent.putExtra("UPDATED_EMAIL",   email)
        resultIntent.putExtra("UPDATED_PHONE",   phone)
        resultIntent.putExtra("UPDATED_ADDRESS", address)
        setResult(Activity.RESULT_OK, resultIntent)

        Toast.makeText(this, "Profile updated successfully! ✅", Toast.LENGTH_SHORT).show()
        finish()
    }
}