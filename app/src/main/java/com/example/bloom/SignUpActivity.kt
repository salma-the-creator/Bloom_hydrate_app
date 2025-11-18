package com.example.bloom

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.bloom.R
import com.example.bloom.data.local.database.DatabaseModule
import com.example.bloom.data.local.datastore.SessionDataStore
import com.example.bloom.data.repository.UserRepository
import com.example.bloom.domain.model.User
import com.example.bloom.util.PasswordHasher
import com.example.bloom.util.TripleTapListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class SignUpActivity : AppCompatActivity() {

    private lateinit var fullNameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var birthdayInput: EditText
    private lateinit var signupButton: View
    private lateinit var loginLink: View
    private lateinit var rootLayout: ViewGroup
    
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
        setContentView(R.layout.activity_signup)
        setupWindowInsets()
        initializeViews()
        setupClickListeners()
        setupBirthdayPicker()
        
        // Setup triple tap after views are initialized
        findViewById<View>(android.R.id.content).post {
            setupTripleTapDevShortcut()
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
        birthdayInput = findViewById(R.id.birthday_input)
        signupButton = findViewById(R.id.signup_button)
        loginLink = findViewById(R.id.login_link)
        rootLayout = findViewById(R.id.signup_main)
        
        // Make birthday input non-editable (only via date picker)
        birthdayInput.inputType = InputType.TYPE_NULL
        birthdayInput.isFocusable = false
        
        // Disable autofill for all inputs
        disableAllSuggestions(fullNameInput)
        disableAllSuggestions(emailInput)
        disableAllSuggestions(passwordInput)
        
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

    private fun setupBirthdayPicker() {
        birthdayInput.setOnClickListener {
            showDatePicker()
        }
    }
    
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        
        // Set max date to today (can't select future dates)
        val maxDate = calendar.timeInMillis
        
        // Set min date to 100 years ago
        calendar.add(Calendar.YEAR, -100)
        val minDate = calendar.timeInMillis
        
        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                val birthdayTimestamp = selectedCalendar.timeInMillis
                
                // Format: DD/MM/YYYY
                val formattedDate = String.format(
                    "%02d/%02d/%04d",
                    selectedDay,
                    selectedMonth + 1,
                    selectedYear
                )
                birthdayInput.setText(formattedDate)
                birthdayInput.tag = birthdayTimestamp // Store timestamp in tag
            },
            year,
            month,
            day
        )
        
        datePickerDialog.datePicker.maxDate = maxDate
        datePickerDialog.datePicker.minDate = minDate
        datePickerDialog.show()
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
        val birthdayTimestamp = birthdayInput.tag as? Long

        // Validation
        when {
            fullName.isBlank() -> {
                showError("Please enter your full name")
                fullNameInput.requestFocus()
                return
            }
            email.isBlank() -> {
                showError("Please enter your email")
                emailInput.requestFocus()
                return
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                showError("Please enter a valid email address")
                emailInput.requestFocus()
                return
            }
            password.isBlank() -> {
                showError("Please enter a password")
                passwordInput.requestFocus()
                return
            }
            password.length < 6 -> {
                showError("Password must be at least 6 characters")
                passwordInput.requestFocus()
                return
            }
            birthdayTimestamp == null -> {
                showError("Please select your birthday")
                birthdayInput.requestFocus()
                return
            }
            !isAgeValid(birthdayTimestamp) -> {
                showError("You must be at least 18 years old")
                birthdayInput.requestFocus()
                return
            }
            else -> {
                // Perform sign up logic
                performSignUp(fullName, email, password, birthdayTimestamp)
            }
        }
    }
    
    private fun isAgeValid(birthdayTimestamp: Long): Boolean {
        val calendar = Calendar.getInstance()
        val today = calendar.timeInMillis
        
        val ageInMillis = today - birthdayTimestamp
        val ageInYears = ageInMillis / (1000L * 60 * 60 * 24 * 365)
        
        return ageInYears >= 18
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun performSignUp(fullName: String, email: String, password: String, birthdayTimestamp: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Check if email already exists
                if (userRepository.emailExists(email)) {
                    runOnUiThread {
                        showError("Email already exists. Please use a different email or log in.")
                        emailInput.requestFocus()
                    }
                    return@launch
                }
                
                // Hash password
                val passwordHash = PasswordHasher.hashPassword(password)
                
                // Calculate age from birthday
                val calendar = Calendar.getInstance()
                val birthdayCalendar = Calendar.getInstance().apply {
                    timeInMillis = birthdayTimestamp
                }
                val age = calendar.get(Calendar.YEAR) - birthdayCalendar.get(Calendar.YEAR)
                val ageAdjusted = if (calendar.get(Calendar.DAY_OF_YEAR) < birthdayCalendar.get(Calendar.DAY_OF_YEAR)) {
                    age - 1
                } else {
                    age
                }
                
                // Create user
                val user = User(
                    id = 0,
                    name = fullName,
                    email = email,
                    passwordHash = passwordHash,
                    birthday = birthdayTimestamp,
                    age = ageAdjusted,
                    height = null,
                    weight = null,
                    dailyGoal = 2000,
                    level = 1,
                    levelTitle = "Beginner",
                    createdAt = System.currentTimeMillis()
                )
                
                // Insert user into database
                val userId = userRepository.insertUser(user)
                
                // Save session
                sessionDataStore.saveSession(userId, email)
                
                Log.d(TAG, "User signed up successfully: $email (ID: $userId)")
                
                // Navigate to UserInfoActivity to collect additional info
                runOnUiThread {
                    val intent = Intent(this@SignUpActivity, UserInfoActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error during sign up: ${e.message}", e)
                runOnUiThread {
                    showError("An error occurred. Please try again.")
                }
            }
        }
    }

    private fun handleLogin() {
        Log.d(TAG, "Login link clicked")
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
    
    private fun setupTripleTapDevShortcut() {
        tripleTapListener = TripleTapListener(this) {
            runOnUiThread {
                Log.d(TAG, "Triple tap detected! Autofilling fields...")
                autofillSignUpFields()
                Toast.makeText(this@SignUpActivity, "Fields autofilled!", Toast.LENGTH_SHORT).show()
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
    
    private fun autofillSignUpFields() {
        fullNameInput.setText("Test User")
        emailInput.setText("test@example.com")
        passwordInput.setText("test123")
        
        // Set birthday to 25 years ago (valid age >= 18)
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.YEAR, -25)
        val birthdayTimestamp = calendar.timeInMillis
        
        val formattedDate = String.format(
            "%02d/%02d/%04d",
            calendar.get(Calendar.DAY_OF_MONTH),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.YEAR)
        )
        birthdayInput.setText(formattedDate)
        birthdayInput.tag = birthdayTimestamp
        
        Log.d(TAG, "Sign up fields autofilled with test values")
    }

    companion object {
        private const val TAG = "SignUpActivity"
    }
}

