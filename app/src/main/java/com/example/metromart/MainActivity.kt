package com.example.metromart

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var db: FirebaseFirestore

    // ── Google Sign-In launcher ───────────────────────────────────
    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            firebaseAuthWithGoogle(account)
        } catch (e: ApiException) {
            findViewById<MaterialButton>(R.id.btnGoogle).apply {
                isEnabled = true
                text = "Google"
            }
            Toast.makeText(this, "Google sign-in failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ── Firebase ──────────────────────────────────────────────
        auth = FirebaseAuth.getInstance()
        db   = FirebaseFirestore.getInstance()

        // ── Google setup ──────────────────────────────────────────
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("985935122703-lg5kqjf65usm7geg6vipsphs0i4s8bbs.apps.googleusercontent.com")
            .requestEmail()
            .requestProfile()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        // ── Views ─────────────────────────────────────────────────
        val emailLayout      = findViewById<TextInputLayout>(R.id.emailLayout)
        val passwordLayout   = findViewById<TextInputLayout>(R.id.passwordLayout)
        val etEmail          = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword       = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin         = findViewById<MaterialButton>(R.id.btnLogin)
        val btnGoogle        = findViewById<MaterialButton>(R.id.btnGoogle)
        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)
        val tvSignUp         = findViewById<TextView>(R.id.tvSignUp)
        val tvErrorMessage   = findViewById<TextView>(R.id.tvErrorMessage)

        // ── Clear errors as user types ────────────────────────────
        val clearErrors = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                emailLayout.error = null
                emailLayout.isErrorEnabled = false
                passwordLayout.error = null
                passwordLayout.isErrorEnabled = false
                tvErrorMessage.visibility = View.GONE
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }
        etEmail.addTextChangedListener(clearErrors)
        etPassword.addTextChangedListener(clearErrors)

        // ── Login Button (Firebase Auth) ──────────────────────────
        btnLogin.setOnClickListener {
            val email    = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            emailLayout.error = null
            emailLayout.isErrorEnabled = false
            passwordLayout.error = null
            passwordLayout.isErrorEnabled = false
            tvErrorMessage.visibility = View.GONE

            if (email.isEmpty()) {
                emailLayout.isErrorEnabled = true
                emailLayout.error = "Please enter your email"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                passwordLayout.isErrorEnabled = true
                passwordLayout.error = "Please enter your password"
                return@setOnClickListener
            }

            btnLogin.isEnabled = false
            btnLogin.text = "Signing in..."

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    btnLogin.isEnabled = true
                    btnLogin.text = "Log In"

                    if (task.isSuccessful) {
                        tvErrorMessage.visibility = View.GONE
                        emailLayout.isErrorEnabled = false
                        passwordLayout.isErrorEnabled = false

                        val uid = auth.currentUser?.uid ?: ""

                        // ── Fetch full profile from Firestore ──────
                        db.collection("users").document(uid).get()
                            .addOnSuccessListener { document ->
                                val prefs = getSharedPreferences("MetromartUser", MODE_PRIVATE)
                                prefs.edit()
                                    .putString("USER_NAME",    document.getString("name")    ?: "")
                                    .putString("USER_EMAIL",   document.getString("email")   ?: email)
                                    .putString("USER_PHONE",   document.getString("phone")   ?: "")
                                    .putString("USER_ADDRESS", document.getString("address") ?: "")
                                    .apply()

                                Toast.makeText(this, "Login successful! Welcome back 👋", Toast.LENGTH_SHORT).show()
                                goToDashboard(email)
                            }
                            .addOnFailureListener {
                                // Firestore fetch failed — still proceed with just email
                                val prefs = getSharedPreferences("MetromartUser", MODE_PRIVATE)
                                prefs.edit()
                                    .putString("USER_EMAIL", email)
                                    .apply()

                                Toast.makeText(this, "Login successful! Welcome back 👋", Toast.LENGTH_SHORT).show()
                                goToDashboard(email)
                            }

                    } else {
                        emailLayout.isErrorEnabled = true
                        emailLayout.error = " "
                        passwordLayout.isErrorEnabled = true
                        passwordLayout.error = " "
                        tvErrorMessage.visibility = View.VISIBLE
                        tvErrorMessage.text = "❌  Incorrect email or password. Please try again."
                    }
                }
        }

        // ── Google Sign-In ────────────────────────────────────────
        btnGoogle.setOnClickListener {
            emailLayout.isErrorEnabled = false
            passwordLayout.isErrorEnabled = false
            tvErrorMessage.visibility = View.GONE
            btnGoogle.isEnabled = false
            btnGoogle.text = "Signing in..."
            googleSignInClient.signOut().addOnCompleteListener {
                googleSignInLauncher.launch(googleSignInClient.signInIntent)
            }
        }

        // ── Forgot Password (Firebase reset email) ────────────────
        tvForgotPassword.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your email first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            auth.sendPasswordResetEmail(email)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Password reset email sent to $email 📧", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }

        // ── Sign Up ───────────────────────────────────────────────
        tvSignUp.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    // ── Firebase auth with Google ─────────────────────────────────
    private fun firebaseAuthWithGoogle(account: GoogleSignInAccount) {
        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                val btnGoogle = findViewById<MaterialButton>(R.id.btnGoogle)
                btnGoogle.isEnabled = true
                btnGoogle.text = "Google"

                if (task.isSuccessful) {
                    val user  = auth.currentUser
                    val name  = user?.displayName ?: "Google User"
                    val email = user?.email       ?: ""
                    val uid   = user?.uid         ?: ""
                    val photo = user?.photoUrl?.toString() ?: ""

                    val userDoc = db.collection("users").document(uid)

                    userDoc.get()
                        .addOnSuccessListener { document ->
                            val prefs = getSharedPreferences("MetromartUser", MODE_PRIVATE)

                            if (!document.exists()) {
                                // ── New Google user — create Firestore doc ──
                                val userData = hashMapOf(
                                    "name"      to name,
                                    "email"     to email,
                                    "phone"     to "",
                                    "address"   to "",
                                    "uid"       to uid,
                                    "createdAt" to Timestamp.now(),
                                    "loginType" to "google"
                                )
                                userDoc.set(userData)

                                prefs.edit()
                                    .putString("USER_NAME",     name)
                                    .putString("USER_EMAIL",    email)
                                    .putString("USER_PHONE",    "")
                                    .putString("USER_ADDRESS",  "")
                                    .putString("USER_PASSWORD", "google_auth")
                                    .putString("USER_PHOTO",    photo)
                                    .apply()

                                Toast.makeText(this, "Welcome, $name! 👋", Toast.LENGTH_SHORT).show()
                                goToDashboard(email)

                            } else {
                                // ── Existing Google user — fetch saved profile ──
                                prefs.edit()
                                    .putString("USER_NAME",     document.getString("name")    ?: name)
                                    .putString("USER_EMAIL",    document.getString("email")   ?: email)
                                    .putString("USER_PHONE",    document.getString("phone")   ?: "")
                                    .putString("USER_ADDRESS",  document.getString("address") ?: "")
                                    .putString("USER_PASSWORD", "google_auth")
                                    .putString("USER_PHOTO",    photo)
                                    .apply()

                                Toast.makeText(this, "Welcome back, $name! 👋", Toast.LENGTH_SHORT).show()
                                goToDashboard(email)
                            }
                        }
                        .addOnFailureListener {
                            // Firestore failed — save basic info and proceed
                            val prefs = getSharedPreferences("MetromartUser", MODE_PRIVATE)
                            prefs.edit()
                                .putString("USER_NAME",     name)
                                .putString("USER_EMAIL",    email)
                                .putString("USER_PHONE",    "")
                                .putString("USER_ADDRESS",  "")
                                .putString("USER_PASSWORD", "google_auth")
                                .putString("USER_PHOTO",    photo)
                                .apply()

                            Toast.makeText(this, "Welcome, $name! 👋", Toast.LENGTH_SHORT).show()
                            goToDashboard(email)
                        }

                } else {
                    Toast.makeText(this, "Google sign-in failed. Try again.", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun goToDashboard(email: String) {
        val intent = Intent(this, DashboardActivity::class.java)
        intent.putExtra("USER_EMAIL", email)
        startActivity(intent)
        finish()
    }
}