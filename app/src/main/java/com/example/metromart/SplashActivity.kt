package com.example.metromart

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AlphaAnimation
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SplashActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var dotStep = 0

    private val loadingMessages = listOf(
        "Loading...",
        "Getting things ready...",
        "Almost there...",
        "Welcome to MetroMart! 🛒"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.splashMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val dot1 = findViewById<View>(R.id.dot1)
        val dot2 = findViewById<View>(R.id.dot2)
        val dot3 = findViewById<View>(R.id.dot3)
        val tvLoadingText = findViewById<TextView>(R.id.tvLoadingText)

        // Fade in the whole screen
        val fadeIn = AlphaAnimation(0f, 1f).apply {
            duration = 600
            fillAfter = true
        }
        findViewById<View>(R.id.splashMain).startAnimation(fadeIn)

        // Animate dots every 400ms
        val dotRunnable = object : Runnable {
            override fun run() {
                dotStep = (dotStep + 1) % 3
                dot1.setBackgroundResource(if (dotStep == 0) R.drawable.dot_white else R.drawable.dot_white_faded)
                dot2.setBackgroundResource(if (dotStep == 1) R.drawable.dot_white else R.drawable.dot_white_faded)
                dot3.setBackgroundResource(if (dotStep == 2) R.drawable.dot_white else R.drawable.dot_white_faded)
                handler.postDelayed(this, 400)
            }
        }
        handler.postDelayed(dotRunnable, 400)

        // Cycle loading messages
        handler.postDelayed({ tvLoadingText.text = loadingMessages[1] }, 800)
        handler.postDelayed({ tvLoadingText.text = loadingMessages[2] }, 1600)
        handler.postDelayed({ tvLoadingText.text = loadingMessages[3] }, 2200)

        // Navigate to Login after 3 seconds
        handler.postDelayed({
            handler.removeCallbacksAndMessages(null)
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 3000)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}