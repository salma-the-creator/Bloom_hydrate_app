package com.example.bloom

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GestureDetectorCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.bloom.R
import com.example.bloom.util.TripleTapListener

class SignUpActivity : AppCompatActivity() {

    private lateinit var fullNameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var signupButton: View
    private lateinit var loginLink: View
    private lateinit var rootLayout: ViewGroup
    
    private lateinit var gestureDetector: GestureDetectorCompat

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setupWindow()
        setContentView(R.layout.activity_signup)
        setupWindowInsets()
        initializeViews()
        setupClickListeners()
        
        // Attendre que la vue soit complètement chargée
        window.decorView.post {
            enableAutoFillShortcut()
        }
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
            val signupMain = findViewById<android.view.ViewGroup>(R.id.signup_main)
            ViewCompat.setOnApplyWindowInsetsListener(signupMain) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(0, 0, 0, 0)
                insets
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting window insets: ${e.message}", e)
        }
    }

    private fun initializeViews() {
        fullNameInput = findViewById(R.id.full_name_input)
        emailInput = findViewById(R.id.email_input)
        passwordInput = findViewById(R.id.password_input)
        signupButton = findViewById(R.id.signup_button)
        loginLink = findViewById(R.id.login_link)
        rootLayout = findViewById(R.id.signup_main)
        
        // Load and animate articleGif like in blog
        val articleGif = findViewById<ImageView>(R.id.articleGif)
        articleGif?.let {
            // Load GIF animation with Glide
            Glide.with(this)
                .asGif()
                .load(R.drawable.water_anim)
                .into(it)
            
            // Animate the GIF
            it.animate()
                .alpha(1f)
                .scaleX(1.3f)
                .scaleY(1.3f)
                .setDuration(600)
                .start()
        }

        Log.d(TAG, "Views initialized successfully")
    }
    
    private fun enableAutoFillShortcut() {
        Log.d(TAG, "🔧 Setting up triple tap listeners using TripleTapListener...")
        
        // Create gesture detector
        gestureDetector = GestureDetectorCompat(
            this,
            TripleTapListener(this) {
                Log.d(TAG, "✅✅✅ TRIPLE TAP CONFIRMED! Auto-filling...")
                autofillSignUpFields()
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
            R.id.create_account_text,
            R.id.signup_card,
            R.id.signup_main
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
        
        // Try to find NestedScrollView if it exists
        try {
            val nestedScrollView = findViewById<androidx.core.widget.NestedScrollView>(R.id.nested_scroll_view)
            if (nestedScrollView != null) {
                nestedScrollView.setOnTouchListener(touchListener)
                nestedScrollView.isClickable = true
                nestedScrollView.isFocusable = true
                attachedCount++
                Log.d(TAG, "✅ Attached to NestedScrollView")
            }
        } catch (e: Exception) {
            Log.d(TAG, "ℹ️ NestedScrollView not found, skipping")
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

    private fun autofillSignUpFields() {
        try {
            Log.d(TAG, "🚀 Starting autofill...")
            
            // Vérifier que les vues sont initialisées
            if (!::fullNameInput.isInitialized || !::emailInput.isInitialized || !::passwordInput.isInitialized) {
                Log.e(TAG, "❌ EditText not initialized!")
                return
            }
            
            Log.d(TAG, "📝 Setting text values directly...")
            
            // Remplir les champs directement - SANS changer inputType d'abord
            fullNameInput.setText("Test User")
            emailInput.setText("test@bloom.app")
            passwordInput.setText("12345678")
            
            // Forcer la mise à jour du texte
            fullNameInput.setSelection(fullNameInput.text.length)
            emailInput.setSelection(emailInput.text.length)
            passwordInput.setSelection(passwordInput.text.length)
            
            // Vérifier immédiatement les valeurs
            val nameValue = fullNameInput.text.toString()
            val emailValue = emailInput.text.toString()
            val passwordValue = passwordInput.text.toString()
            
            Log.d(TAG, "📋 Values set - Name: '$nameValue', Email: '$emailValue', Password: '$passwordValue'")
            
            // Maintenant désactiver les suggestions APRÈS avoir rempli
            disableAllSuggestions(fullNameInput)
            disableAllSuggestions(emailInput)
            disableAllSuggestions(passwordInput)
            
            // Try to find age_input if it exists
            try {
                val ageInput = findViewById<EditText>(R.id.age_input)
                if (ageInput != null) {
                    ageInput.setText("25")
                    ageInput.setSelection(ageInput.text.length)
                    disableAllSuggestions(ageInput)
                    ageInput.clearFocus()
                    Log.d(TAG, "✅ Age field filled: ${ageInput.text}")
                }
            } catch (e: Exception) {
                Log.d(TAG, "ℹ️ Age field not found, skipping")
            }
            
            // Forcer le refresh visuel
            fullNameInput.invalidate()
            emailInput.invalidate()
            passwordInput.invalidate()
            
            // Clear focus to prevent keyboard from showing suggestions
            fullNameInput.clearFocus()
            emailInput.clearFocus()
            passwordInput.clearFocus()
            
            // Hide keyboard
            val imm = getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.hideSoftInputFromWindow(fullNameInput.windowToken, 0)
            imm.hideSoftInputFromWindow(emailInput.windowToken, 0)
            imm.hideSoftInputFromWindow(passwordInput.windowToken, 0)
            
            // Vérifier les valeurs finales
            val finalName = fullNameInput.text.toString()
            val finalEmail = emailInput.text.toString()
            val finalPassword = passwordInput.text.toString()
            Log.d(TAG, "✅ Autofill complete! Name: '$finalName', Email: '$finalEmail', Password: '$finalPassword'")

        } catch (e: Exception) {
            Log.e(TAG, "❌ Error in autofill: ${e.message}", e)
            e.printStackTrace()
        }
    }
    
    private fun disableAllSuggestions(editText: EditText) {
        try {
            // Disable autofill completely
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                editText.setImportantForAutofill(android.view.View.IMPORTANT_FOR_AUTOFILL_NO)
                editText.setAutofillHints(null)
            }
            
            // Ne pas changer inputType complètement, juste désactiver les suggestions
            // Garder le type original mais ajouter le flag NO_SUGGESTIONS
            val currentInputType = editText.inputType
            editText.setRawInputType(currentInputType or android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS)
            
            // Disable IME suggestions
            editText.imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_NEXT
            
        } catch (e: Exception) {
            Log.e(TAG, "Error disabling suggestions: ${e.message}", e)
        }
    }

    private fun setupClickListeners() {
        // Sign up button click listener
        signupButton.setOnClickListener {
            handleSignUp()
        }

        // Login link click listener
        loginLink.setOnClickListener {
            handleLogin()
        }
    }

    private fun handleSignUp() {
        val fullName = fullNameInput.text.toString().trim()
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()

        when {
            fullName.isBlank() -> {
                fullNameInput.requestFocus()
            }
            email.isBlank() -> {
                emailInput.requestFocus()
            }
            password.isBlank() -> {
                passwordInput.requestFocus()
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                emailInput.requestFocus()
            }
            password.length < 6 -> {
                passwordInput.requestFocus()
            }
            else -> {
                // Perform sign up logic here
                performSignUp(fullName, email, password)
            }
        }
    }

    private fun performSignUp(fullName: String, email: String, password: String) {
        Log.d(TAG, "Sign up attempt for: $email")
        // TODO: Implement actual sign up logic (API call, registration, etc.)
        // Navigate to UserInfoActivity to collect additional info, then MainNavigationActivity
        val intent = Intent(this, UserInfoActivity::class.java)
        intent.putExtra("email", email)
        intent.putExtra("fullName", fullName)
        startActivity(intent)
        finish()
    }

    private fun handleLogin() {
        Log.d(TAG, "Login link clicked")
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }


    companion object {
        private const val TAG = "SignUpActivity"
    }
}

