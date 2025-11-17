package com.example.bloom

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GestureDetectorCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.bloom.util.TripleTapListener

class LoginActivity : AppCompatActivity() {

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: View
    private lateinit var signupLink: View
    private lateinit var gestureDetector: GestureDetectorCompat

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupWindow()
        setContentView(R.layout.activity_login)
        setupWindowInsets()

        initializeViews()
        setupClickListeners()
        
        // Attendre que la vue soit complètement chargée
        window.decorView.post {
            setupTripleTapDevShortcut()
        }
    }

    private fun setupWindow() {
        enableEdgeToEdge()
        window.apply {
            statusBarColor = android.graphics.Color.TRANSPARENT
            navigationBarColor = android.graphics.Color.TRANSPARENT
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        }
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login_main)) { v, insets ->
            v.setPadding(0, 0, 0, 0)
            insets
        }
    }

    private fun initializeViews() {
        emailInput = findViewById(R.id.email_input)
        passwordInput = findViewById(R.id.password_input)
        loginButton = findViewById(R.id.login_button)
        signupLink = findViewById(R.id.signup_link)

        // Disable all autofill, suggestions, and autocomplete
        disableAllSuggestions(emailInput)
        disableAllSuggestions(passwordInput)

        // GIF animation
        val gifView = findViewById<ImageView>(R.id.articleGif)
        gifView?.let {
            Glide.with(this)
                .asGif()
                .load(R.drawable.water_anim)
                .into(it)
        }

        Log.d(TAG, "Views initialized successfully")
    }
    
    private fun disableAllSuggestions(editText: EditText) {
        // Disable autofill completely
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            editText.setImportantForAutofill(android.view.View.IMPORTANT_FOR_AUTOFILL_NO)
            editText.setAutofillHints(null)
        }
        
        // Force inputType to textVisiblePassword (no suggestions)
        editText.inputType = android.text.InputType.TYPE_CLASS_TEXT or 
                            android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        
        // Disable auto-correction and suggestions
        editText.setRawInputType(android.text.InputType.TYPE_CLASS_TEXT or 
                                android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD)
        
        // Disable IME suggestions
        editText.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_NEXT
    }

    private fun setupClickListeners() {

        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                return@setOnClickListener
            }

            performLogin(email, password)
        }

        signupLink.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }
    }

    // 🔥 Triple tap to auto-fill (DEV MODE)
    private fun setupTripleTapDevShortcut() {
        Log.d(TAG, "🔧 Setting up triple tap listeners using TripleTapListener...")
        
        // Create gesture detector
        gestureDetector = GestureDetectorCompat(
            this,
            TripleTapListener(this) {
                Log.d(TAG, "✅✅✅ TRIPLE TAP CONFIRMED! Auto-filling...")
                autofillLogin()
            }
        )
        
        // Create touch listener that forwards events to gesture detector
        val touchListener = View.OnTouchListener { view, event ->
            val handled = gestureDetector.onTouchEvent(event)
            Log.d(TAG, "Touch event on ${view.javaClass.simpleName}: action=${event.action}, handled=$handled")
            false // Always return false to allow other interactions
        }
        
        // Try to attach to multiple views
        val viewsToTry = listOf(
            R.id.logo_section,
            R.id.welcome_text,
            R.id.login_card,
            R.id.nested_scroll_view,
            R.id.login_main
        )
        
        var attachedCount = 0
        viewsToTry.forEach { viewId ->
            try {
                val view = findViewById<View>(viewId)
                if (view != null) {
                    view.setOnTouchListener(touchListener)
                    view.isClickable = true
                    view.isFocusable = true
                    attachedCount++
                    Log.d(TAG, "✅ Attached listener to: ${resources.getResourceEntryName(viewId)}")
                } else {
                    Log.w(TAG, "⚠️ View not found: ${resources.getResourceEntryName(viewId)}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error attaching to ${resources.getResourceEntryName(viewId)}: ${e.message}")
            }
        }
        
        // Also attach to root view as fallback
        try {
            val rootView = window.decorView.rootView
            rootView.setOnTouchListener(touchListener)
            rootView.isClickable = true
            rootView.isFocusable = true
            attachedCount++
            Log.d(TAG, "✅ Also attached to root view")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error attaching to root view: ${e.message}")
        }
        
        Log.d(TAG, "✅ Triple tap listeners attached to $attachedCount views using TripleTapListener")
    }

    // ⭐ Auto-fill without keyboard overriding the values
    private fun autofillLogin() {
        try {
            Log.d(TAG, "🚀 Starting autofill...")
            
            // Vérifier que les vues sont initialisées
            if (!::emailInput.isInitialized || !::passwordInput.isInitialized) {
                Log.e(TAG, "❌ EditText not initialized!")
                return
            }
            
            // Ensure autofill is disabled before setting text
            disableAllSuggestions(emailInput)
            disableAllSuggestions(passwordInput)
            
            Log.d(TAG, "📝 Setting text values...")
            
            // Fill values programmatically
            emailInput.setText("test@bloom.app")
            passwordInput.setText("12345678")
            
            // Force update
            emailInput.invalidate()
            passwordInput.invalidate()
            
            // Clear focus to prevent keyboard from showing suggestions
            emailInput.clearFocus()
            passwordInput.clearFocus()
            
            // Masquer le clavier
            val imm = getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.hideSoftInputFromWindow(emailInput.windowToken, 0)
            imm.hideSoftInputFromWindow(passwordInput.windowToken, 0)
            
            // Vérifier que les valeurs sont bien définies
            val emailValue = emailInput.text.toString()
            val passwordValue = passwordInput.text.toString()
            Log.d(TAG, "✅ Autofill complete! Email: $emailValue, Password: $passwordValue")

        } catch (e: Exception) {
            Log.e(TAG, "❌ Error in autofill: ${e.message}", e)
            e.printStackTrace()
        }
    }

    private fun performLogin(email: String, password: String) {
        val intent = Intent(this, MainNavigationActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    companion object {
        private const val TAG = "LoginActivity"
    }
}
