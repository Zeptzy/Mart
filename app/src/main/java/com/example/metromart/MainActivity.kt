package com.example.metromart

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class MainActivity : AppCompatActivity() {

    // Hardcoded test account
    private val testEmail = "user@metromart.com"
    private val testPassword = "metromart123"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val emailLayout      = findViewById<TextInputLayout>(R.id.emailLayout)
        val passwordLayout   = findViewById<TextInputLayout>(R.id.passwordLayout)
        val etEmail          = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword       = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin         = findViewById<MaterialButton>(R.id.btnLogin)
        val btnGoogle        = findViewById<MaterialButton>(R.id.btnGoogle)
        val btnFacebook      = findViewById<MaterialButton>(R.id.btnFacebook)
        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)
        val tvSignUp         = findViewById<TextView>(R.id.tvSignUp)
        val tvErrorMessage   = findViewById<TextView>(R.id.tvErrorMessage)

        // ── Clear errors as user types ────────────────────────────
        etEmail.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                emailLayout.error = null
                emailLayout.isErrorEnabled = false
                tvErrorMessage.visibility = View.GONE
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        etPassword.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                passwordLayout.error = null
                passwordLayout.isErrorEnabled = false
                tvErrorMessage.visibility = View.GONE
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // ── Login Button ──────────────────────────────────────────
        btnLogin.setOnClickListener {
            val email    = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            // Reset all errors first
            emailLayout.error = null
            emailLayout.isErrorEnabled = false
            passwordLayout.error = null
            passwordLayout.isErrorEnabled = false
            tvErrorMessage.visibility = View.GONE

            // Empty field checks
            if (email.isEmpty()) {
                emailLayout.isErrorEnabled = true
                emailLayout.error = "Please enter your email or mobile number"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                passwordLayout.isErrorEnabled = true
                passwordLayout.error = "Please enter your password"
                return@setOnClickListener
            }

            // Check registered account from SharedPreferences
            val prefs: SharedPreferences = getSharedPreferences("MetromartUser", MODE_PRIVATE)
            val savedEmail    = prefs.getString("USER_EMAIL", null)
            val savedPassword = prefs.getString("USER_PASSWORD", null)

            val isRegisteredUser  = savedEmail != null && email == savedEmail && password == savedPassword
            val isTestUser        = email == testEmail && password == testPassword

            if (isRegisteredUser || isTestUser) {
                // ✅ Success — clear errors and go to dashboard
                emailLayout.error = null
                emailLayout.isErrorEnabled = false
                passwordLayout.error = null
                passwordLayout.isErrorEnabled = false
                tvErrorMessage.visibility = View.GONE

                Toast.makeText(this, "Login successful! Welcome back 👋", Toast.LENGTH_SHORT).show()
                goToDashboard(email)
            } else {
                // ❌ Wrong credentials — show clear error indicators
                emailLayout.isErrorEnabled = true
                emailLayout.error = " "  // makes box go red without text under it
                passwordLayout.isErrorEnabled = true
                passwordLayout.error = " "  // makes box go red without text under it

                // Show clear error message between fields and button
                tvErrorMessage.visibility = View.VISIBLE
                tvErrorMessage.text = "❌  Incorrect email or password. Please try again."
            }
        }

        // ── Google Login ──────────────────────────────────────────
        btnGoogle.setOnClickListener {
            // Clear any existing errors
            emailLayout.error = null
            emailLayout.isErrorEnabled = false
            passwordLayout.error = null
            passwordLayout.isErrorEnabled = false
            tvErrorMessage.visibility = View.GONE

            // Show loading state
            btnGoogle.isEnabled = false
            btnGoogle.text = "Signing in..."

            // Simulate Google sign-in delay
            btnGoogle.postDelayed({
                btnGoogle.isEnabled = true
                btnGoogle.text = "Google"

                // Save Google user to SharedPreferences
                val prefs = getSharedPreferences("MetromartUser", MODE_PRIVATE)
                val googleEmail = "google.user@gmail.com"
                prefs.edit()
                    .putString("USER_NAME", "Google User")
                    .putString("USER_EMAIL", googleEmail)
                    .putString("USER_PHONE", "+63 900 000 0001")
                    .putString("USER_PASSWORD", "google_auth")
                    .apply()

                Toast.makeText(this, "Signed in with Google ✅", Toast.LENGTH_SHORT).show()
                goToDashboard(googleEmail)
            }, 1500)
        }

        // ── Facebook Login ────────────────────────────────────────
        btnFacebook.setOnClickListener {
            // Clear any existing errors
            emailLayout.error = null
            emailLayout.isErrorEnabled = false
            passwordLayout.error = null
            passwordLayout.isErrorEnabled = false
            tvErrorMessage.visibility = View.GONE

            // Show loading state
            btnFacebook.isEnabled = false
            btnFacebook.text = "Signing in..."

            // Simulate Facebook sign-in delay
            btnFacebook.postDelayed({
                btnFacebook.isEnabled = true
                btnFacebook.text = "Facebook"

                // Save Facebook user to SharedPreferences
                val prefs = getSharedPreferences("MetromartUser", MODE_PRIVATE)
                val fbEmail = "facebook.user@fb.com"
                prefs.edit()
                    .putString("USER_NAME", "Facebook User")
                    .putString("USER_EMAIL", fbEmail)
                    .putString("USER_PHONE", "+63 900 000 0002")
                    .putString("USER_PASSWORD", "facebook_auth")
                    .apply()

                Toast.makeText(this, "Signed in with Facebook ✅", Toast.LENGTH_SHORT).show()
                goToDashboard(fbEmail)
            }, 1500)
        }

        // ── Forgot Password ───────────────────────────────────────
        tvForgotPassword.setOnClickListener {
            Toast.makeText(this, "Hint: password is \"metromart123\" 😄", Toast.LENGTH_LONG).show()
        }

        // ── Sign Up ───────────────────────────────────────────────
        tvSignUp.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun goToDashboard(email: String) {
        val intent = Intent(this, DashboardActivity::class.java)
        intent.putExtra("USER_EMAIL", email)
        startActivity(intent)
        finish()
    }
}