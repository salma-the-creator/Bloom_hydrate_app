package com.example.bloom

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.bloom.data.local.database.DatabaseModule
import com.example.bloom.data.local.datastore.SessionDataStore
import com.example.bloom.data.repository.UserRepository
import com.example.bloom.domain.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class UserInfoActivity : AppCompatActivity() {

    private lateinit var ageInput: EditText
    private lateinit var heightInput: EditText
    private lateinit var weightInput: EditText
    private lateinit var goalInput: EditText
    private lateinit var continueButton: View
    private lateinit var skipLink: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setupWindow()
        setContentView(R.layout.activity_user_info)
        setupWindowInsets()
        initializeViews()
        setupClickListeners()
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
        try {
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.user_info_main)) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(0, 0, 0, 0)
                insets
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting window insets: ${e.message}", e)
        }
    }

    private fun initializeViews() {
        ageInput = findViewById(R.id.age_input)
        heightInput = findViewById(R.id.height_input)
        weightInput = findViewById(R.id.weight_input)
        goalInput = findViewById(R.id.goal_input)
        continueButton = findViewById(R.id.continue_button)
        skipLink = findViewById(R.id.skip_link)
        
        Log.d(TAG, "Views initialized successfully")
    }

    private fun setupClickListeners() {
        continueButton.setOnClickListener {
            handleContinue()
        }
        
        skipLink.setOnClickListener {
            handleSkip()
        }
    }

    private fun handleContinue() {
        val age = ageInput.text.toString().trim()
        val height = heightInput.text.toString().trim()
        val weight = weightInput.text.toString().trim()
        val goal = goalInput.text.toString().trim()

        when {
            age.isBlank() -> {
                ageInput.requestFocus()
            }
            height.isBlank() -> {
                heightInput.requestFocus()
            }
            weight.isBlank() -> {
                weightInput.requestFocus()
            }
            goal.isBlank() -> {
                goalInput.requestFocus()
            }
            else -> {
                // Validate numeric inputs
                try {
                    val ageValue = age.toInt()
                    val heightValue = height.toInt()
                    val weightValue = weight.toDouble()
                    val goalValue = goal.toInt()
                    
                    if (ageValue <= 0 || ageValue > 150) {
                        ageInput.requestFocus()
                        return
                    }
                    if (heightValue <= 0 || heightValue > 300) {
                        heightInput.requestFocus()
                        return
                    }
                    if (weightValue <= 0 || weightValue > 500) {
                        weightInput.requestFocus()
                        return
                    }
                    if (goalValue <= 0 || goalValue > 10000) {
                        goalInput.requestFocus()
                        return
                    }
                    
                    // Vérifier l'âge >= 18
                    if (ageValue < 18) {
                        Log.e(TAG, "User age is less than 18: $ageValue")
                        // TODO: Show error message to user
                        ageInput.requestFocus()
                        return
                    }
                    
                    // Save user info and navigate
                    saveUserInfo(ageValue, heightValue, weightValue, goalValue)
                } catch (e: NumberFormatException) {
                    Log.e(TAG, "Invalid number format: ${e.message}")
                    // Focus on first invalid field
                    if (age.isBlank() || age.toIntOrNull() == null) {
                        ageInput.requestFocus()
                    } else if (height.isBlank() || height.toIntOrNull() == null) {
                        heightInput.requestFocus()
                    } else if (weight.isBlank() || weight.toDoubleOrNull() == null) {
                        weightInput.requestFocus()
                    } else {
                        goalInput.requestFocus()
                    }
                }
            }
        }
    }

    private fun saveUserInfo(age: Int, height: Int, weight: Double, goal: Int) {
        Log.d(TAG, "Saving user info: age=$age, height=$height, weight=$weight, goal=$goal")
        
        val fullName = intent.getStringExtra("fullName") ?: ""
        val email = intent.getStringExtra("email") ?: ""
        
        if (fullName.isBlank() || email.isBlank()) {
            Log.e(TAG, "Missing required sign up data")
            // TODO: Show error message
            return
        }
        
        val database = DatabaseModule.getDatabase(this)
        val userRepository = UserRepository(database)
        val sessionDataStore = SessionDataStore(this)
        
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Créer l'utilisateur
                val user = User(
                    id = 0,
                    name = fullName,
                    email = email,
                    age = age,
                    height = height,
                    weight = weight.toInt(),
                    dailyGoal = goal,
                    level = 1,
                    levelTitle = "Beginner",
                    createdAt = System.currentTimeMillis()
                )
                
                // Enregistrer l'utilisateur dans Room
                val userId = userRepository.insertUser(user)
                Log.d(TAG, "User created with ID: $userId")
                
                // Sauvegarder la session dans DataStore
                sessionDataStore.saveSession(userId, email)
                Log.d(TAG, "Session saved for user: $userId, navigating to MainNavigationActivity")
                
                // Navigate to main screen
                navigateToMain()
            } catch (e: Exception) {
                Log.e(TAG, "Error saving user info: ${e.message}", e)
                // TODO: Show error message to user
            }
        }
    }

    private fun handleSkip() {
        Log.d(TAG, "User skipped info entry")
        navigateToMain()
    }

    private fun navigateToMain() {
        Log.d(TAG, "Navigating to MainNavigationActivity")
        
        // Start water reminders after user completes profile
        val reminderManager = com.example.bloom.work.WaterReminderManager(this)
        reminderManager.startReminders()
        
        val intent = Intent(this, MainNavigationActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        Log.d(TAG, "Intent started, finishing UserInfoActivity")
        finish()
    }

    companion object {
        private const val TAG = "UserInfoActivity"
    }
}

