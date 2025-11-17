package com.example.bloom

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.view.animation.AnimationUtils
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SplashActivity : AppCompatActivity() {

    private lateinit var loginButton: View
    private lateinit var dot1: View
    private lateinit var dot2: View
    private lateinit var dot3: View
    
    private val autoNavigateDelay: Long = 3000 // 3 secondes
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setupWindow()
        setContentView(R.layout.activity_main)
        setupWindowInsets()
        initializeViews()
        setupClickListeners()
        setupDotAnimations()
        scheduleAutoNavigation()
    }

    private fun setupWindow() {
        // Enable edge-to-edge for glassmorphism effect
        enableEdgeToEdge()
        
        // Make status bar and navigation bar transparent
        window.apply {
            statusBarColor = android.graphics.Color.TRANSPARENT
            navigationBarColor = android.graphics.Color.TRANSPARENT
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        }
    }

    private fun setupWindowInsets() {
        try {
            val mainLayout = findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.main)
            val bloomLogo = findViewById<android.widget.ImageView>(R.id.bloom_logo)
            
            ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { v, insets ->
                // Get system bars insets (status bar, notch, etc.)
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                
                // Apply top inset only to the logo's top margin
                // This ensures the logo starts below the status bar/notch
                // while keeping the rest of the UI at the top
                val layoutParams = bloomLogo.layoutParams as androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
                layoutParams.topMargin = systemBars.top
                bloomLogo.layoutParams = layoutParams
                
                // No padding on root layout - we handle insets via margins
                v.setPadding(0, 0, 0, 0)
                
                insets
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting window insets: ${e.message}", e)
        }
    }

    private fun initializeViews() {
        dot1 = findViewById(R.id.dot_1)
        dot2 = findViewById(R.id.dot_2)
        dot3 = findViewById(R.id.dot_3)
        loginButton = findViewById(R.id.hydrate_button)

        Log.d(TAG, "Views initialized successfully")
    }
    
    private fun setupDotAnimations() {
        try {
            // Animation pour le premier point
            val pulse1 = AnimationUtils.loadAnimation(this, R.anim.pulse)
            dot1.startAnimation(pulse1)
            
            // Animation pour le deuxième point (actif) avec délai
            val pulse2 = AnimationUtils.loadAnimation(this, R.anim.pulse_delayed)
            dot2.startAnimation(pulse2)
            
            // Animation pour le troisième point avec délai plus long
            val pulse3 = AnimationUtils.loadAnimation(this, R.anim.pulse_delayed_2)
            dot3.startAnimation(pulse3)
            
            Log.d(TAG, "Dot animations started successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error setting up dot animations: ${e.message}", e)
            // Continuer même si les animations échouent
        }
    }

    private fun setupClickListeners() {
        // Hydrate button click listener - navigate to login immediately
        loginButton.setOnClickListener {
            // Annuler la navigation automatique si l'utilisateur clique
            handler.removeCallbacksAndMessages(null)
            navigateToLogin()
        }
    }
    
    private fun scheduleAutoNavigation() {
        // Naviguer automatiquement après le délai
        Log.d(TAG, "Scheduling auto navigation in $autoNavigateDelay ms")
        handler.postDelayed({
            Log.d(TAG, "Auto navigation triggered")
            navigateToLogin()
        }, autoNavigateDelay)
    }
    
    private fun navigateToLogin() {
        try {
            Log.d(TAG, "Navigating to LoginActivity")
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        } catch (e: Exception) {
            Log.e(TAG, "Error navigating to LoginActivity: ${e.message}", e)
            e.printStackTrace()
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Nettoyer les callbacks pour éviter les fuites mémoire
        handler.removeCallbacksAndMessages(null)
    }

    companion object {
        private const val TAG = "SplashActivity"
    }
}
