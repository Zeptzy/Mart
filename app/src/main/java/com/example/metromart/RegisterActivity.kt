package com.example.metromart
import com.google.firebase.auth.FirebaseAuth
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)
        auth = FirebaseAuth.getInstance()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.registerMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Views
        val nameLayout = findViewById<TextInputLayout>(R.id.nameLayout)
        val regEmailLayout = findViewById<TextInputLayout>(R.id.regEmailLayout)
        val phoneLayout = findViewById<TextInputLayout>(R.id.phoneLayout)
        val regPasswordLayout = findViewById<TextInputLayout>(R.id.regPasswordLayout)
        val confirmPasswordLayout = findViewById<TextInputLayout>(R.id.confirmPasswordLayout)

        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etRegEmail = findViewById<TextInputEditText>(R.id.etRegEmail)
        val etPhone = findViewById<TextInputEditText>(R.id.etPhone)
        val etRegPassword = findViewById<TextInputEditText>(R.id.etRegPassword)
        val etConfirmPassword = findViewById<TextInputEditText>(R.id.etConfirmPassword)

        val btnRegister = findViewById<MaterialButton>(R.id.btnRegister)
        val tvBackToLogin = findViewById<TextView>(R.id.tvBackToLogin)

        // Register Button
        btnRegister.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etRegEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val password = etRegPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            // Clear previous errors
            nameLayout.error = null
            regEmailLayout.error = null
            phoneLayout.error = null
            regPasswordLayout.error = null
            confirmPasswordLayout.error = null

            // Validation
            if (name.isEmpty()) {
                nameLayout.error = "Please enter your full name"
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                regEmailLayout.error = "Please enter your email"
                return@setOnClickListener
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                regEmailLayout.error = "Please enter a valid email"
                return@setOnClickListener
            }
            if (phone.isEmpty()) {
                phoneLayout.error = "Please enter your phone number"
                return@setOnClickListener
            }
            if (phone.length < 10) {
                phoneLayout.error = "Please enter a valid phone number"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                regPasswordLayout.error = "Please enter a password"
                return@setOnClickListener
            }
            if (password.length < 6) {
                regPasswordLayout.error = "Password must be at least 6 characters"
                return@setOnClickListener
            }
            if (confirmPassword.isEmpty()) {
                confirmPasswordLayout.error = "Please confirm your password"
                return@setOnClickListener
            }
            if (password != confirmPassword) {
                confirmPasswordLayout.error = "Passwords do not match"
                return@setOnClickListener
            }

            // Create user in Firebase Authentication
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        // Get user ID
                        val userId = auth.currentUser?.uid

                        // Save user profile to Firestore
                        val db = FirebaseFirestore.getInstance()
                        val userMap = hashMapOf(
                            "name" to name,
                            "email" to email,
                            "phone" to phone,
                            "createdAt" to System.currentTimeMillis()
                        )

                        db.collection("users")
                            .document(userId!!)
                            .set(userMap)
                            .addOnSuccessListener {
                                // Also save to SharedPreferences for backward compatibility
                                val prefs: SharedPreferences = getSharedPreferences("MetromartUser", MODE_PRIVATE)
                                prefs.edit()
                                    .putString("USER_NAME", name)
                                    .putString("USER_EMAIL", email)
                                    .putString("USER_PHONE", phone)
                                    .putString("USER_PASSWORD", password)
                                    .apply()

                                Toast.makeText(
                                    this,
                                    "Account created successfully! Please log in. 🎉",
                                    Toast.LENGTH_LONG
                                ).show()

                                // Go back to Login
                                val intent = Intent(this, MainActivity::class.java)
                                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                                startActivity(intent)
                                finish()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(this, "Error saving profile: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                    } else {
                        Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }

        // Back to Login
        tvBackToLogin.setOnClickListener {
            finish()
        }
    }
}