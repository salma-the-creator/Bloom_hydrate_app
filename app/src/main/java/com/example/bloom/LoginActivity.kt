package com.example.bloom

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.bloom.data.local.database.DatabaseModule
import com.example.bloom.data.local.datastore.SessionDataStore
import com.example.bloom.data.repository.UserRepository
import com.example.bloom.util.PasswordHasher
import com.example.bloom.util.TripleTapListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: View
    private lateinit var signupLink: View
    private lateinit var userRepository: UserRepository
    private lateinit var sessionDataStore: SessionDataStore
    private var tripleTapListener: TripleTapListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize database and repositories
        val database = DatabaseModule.getDatabase(this)
        userRepository = UserRepository(database)
        sessionDataStore = SessionDataStore(this)

        setupWindow()
        setContentView(R.layout.activity_login)
        setupWindowInsets()

        initializeViews()
        setupClickListeners()
        
        // Setup triple tap after views are initialized
        findViewById<View>(android.R.id.content).post {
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

        disableAllSuggestions(emailInput)
        disableAllSuggestions(passwordInput)

        val gifView = findViewById<ImageView>(R.id.articleGif)
        gifView?.let {
            Glide.with(this)
                .asGif()
                .load(R.drawable.water_anim)
                .into(it)
        }
    }

    private fun disableAllSuggestions(editText: EditText) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            editText.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO)
        }

        editText.inputType =
            android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD

        editText.imeOptions =
            android.view.inputmethod.EditorInfo.IME_ACTION_NEXT
    }
    
    private fun setupTripleTapDevShortcut() {
        tripleTapListener = TripleTapListener(this) {
            runOnUiThread {
                Log.d(TAG, "Triple tap detected! Autofilling fields...")
                autofillLogin()
                Toast.makeText(this@LoginActivity, "Fields autofilled!", Toast.LENGTH_SHORT).show()
            }
        }
        Log.d(TAG, "Triple tap listener created")
    }
    
    override fun dispatchTouchEvent(ev: android.view.MotionEvent?): Boolean {
        ev?.let { event ->
            tripleTapListener?.let { listener ->
                val touchListener = listener.createMultiTouchListener()
                val view = window.decorView.rootView
                val consumed = touchListener.onTouch(view, event)
                if (consumed) {
                    return true
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }
    
    private fun autofillLogin() {
        emailInput.setText("test@example.com")
        passwordInput.setText("test123")
        Log.d(TAG, "Login fields autofilled with test values")
    }

    private fun setupClickListeners() {
        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            // Validation
            when {
                email.isEmpty() -> {
                    showError("Please enter your email")
                    emailInput.requestFocus()
                }
                password.isEmpty() -> {
                    showError("Please enter your password")
                    passwordInput.requestFocus()
                }
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    showError("Please enter a valid email address")
                    emailInput.requestFocus()
                }
                else -> {
                    performLogin(email, password)
                }
            }
        }

        signupLink.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun performLogin(email: String, password: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Hash the password
                val passwordHash = PasswordHasher.hashPassword(password)
                
                // Attempt login
                val user = userRepository.login(email, passwordHash)
                
                if (user != null) {
                    // Login successful - save session
                    sessionDataStore.saveSession(user.id, user.email)
                    
                    Log.d(TAG, "Login successful: ${user.email} (ID: ${user.id})")
                    
                    // Navigate to main activity
                    runOnUiThread {
                        val intent = Intent(this@LoginActivity, MainNavigationActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    }
                } else {
                    // Login failed
                    runOnUiThread {
                        showError("Invalid email or password")
                        passwordInput.requestFocus()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error during login: ${e.message}", e)
                runOnUiThread {
                    showError("An error occurred. Please try again.")
                }
            }
        }
    }

    companion object {
        private const val TAG = "LoginActivity"
    }
}