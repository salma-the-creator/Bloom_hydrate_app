package com.example.bloom.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.example.bloom.LoginActivity
import com.example.bloom.R
import com.example.bloom.data.local.database.DatabaseModule
import com.example.bloom.data.local.datastore.SessionDataStore
import com.example.bloom.dialogs.EditProfileDialog
import com.example.bloom.presentation.viewmodel.ProfileViewModel
import com.example.bloom.presentation.viewmodel.ViewModelFactory
import com.example.bloom.util.ThemeManager
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private lateinit var editProfileButton: ImageView
    private lateinit var userNameText: TextView
    private lateinit var userLevelText: TextView
    private lateinit var ageText: TextView
    private lateinit var heightText: TextView
    private lateinit var weightText: TextView
    private lateinit var goalText: TextView
    private lateinit var totalIntakeText: TextView
    private lateinit var daysActiveText: TextView
    private lateinit var avgDailyText: TextView
    private lateinit var achievementsText: TextView
    
    // Monthly progress views (same as StatsFragment)
    private lateinit var month1Container: LinearLayout
    private lateinit var month1Label: TextView
    private lateinit var progressMonth1: ProgressBar
    private lateinit var month1Percentage: TextView
    
    private lateinit var month2Container: LinearLayout
    private lateinit var month2Label: TextView
    private lateinit var progressMonth2: ProgressBar
    private lateinit var month2Percentage: TextView
    
    private lateinit var month3Container: LinearLayout
    private lateinit var month3Label: TextView
    private lateinit var progressMonth3: ProgressBar
    private lateinit var month3Percentage: TextView
    
    private lateinit var darkModeSwitch: SwitchCompat
    private lateinit var darkModeButton: View
    private lateinit var logoutButton: View

    private val viewModel: ProfileViewModel by viewModels {
        ViewModelFactory(DatabaseModule.getDatabase(requireContext()))
    }
    
    private val sessionDataStore by lazy {
        SessionDataStore(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        setupClickListeners()
        observeViewModel()
    }

    private fun initializeViews(view: View) {
        editProfileButton = view.findViewById(R.id.edit_profile_button)
        userNameText = view.findViewById(R.id.user_name_text)
        userLevelText = view.findViewById(R.id.user_level_text)
        ageText = view.findViewById(R.id.age_text)
        heightText = view.findViewById(R.id.height_text)
        weightText = view.findViewById(R.id.weight_text)
        goalText = view.findViewById(R.id.goal_text)
        totalIntakeText = view.findViewById(R.id.total_intake_text)
        daysActiveText = view.findViewById(R.id.days_active_text)
        avgDailyText = view.findViewById(R.id.avg_daily_text)
        achievementsText = view.findViewById(R.id.achievements_text)
        
        // Monthly progress views (same as StatsFragment)
        month1Container = view.findViewById(R.id.month1_progress_container)
        month1Label = view.findViewById(R.id.month1_label)
        progressMonth1 = view.findViewById(R.id.progress_month1)
        month1Percentage = view.findViewById(R.id.month1_percentage)
        
        month2Container = view.findViewById(R.id.month2_progress_container)
        month2Label = view.findViewById(R.id.month2_label)
        progressMonth2 = view.findViewById(R.id.progress_month2)
        month2Percentage = view.findViewById(R.id.month2_percentage)
        
        month3Container = view.findViewById(R.id.month3_progress_container)
        month3Label = view.findViewById(R.id.month3_label)
        progressMonth3 = view.findViewById(R.id.progress_month3)
        month3Percentage = view.findViewById(R.id.month3_percentage)
        
        darkModeSwitch = view.findViewById(R.id.dark_mode_switch)
        darkModeButton = view.findViewById(R.id.dark_mode_button)
        logoutButton = view.findViewById(R.id.logout_button)

        Log.d(TAG, "Views initialized successfully")
    }

    private fun setupClickListeners() {
        // Edit profile button
        editProfileButton.setOnClickListener {
            handleEditProfile()
        }
        
        // Initialize dark mode switch state
        darkModeSwitch.isChecked = ThemeManager.isDarkModeEnabled(requireContext())
        
        // Dark mode switch listener
        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            ThemeManager.setDarkMode(requireContext(), isChecked)
            // Restart activity to apply theme changes
            activity?.recreate()
        }
        
        // Dark mode button click (toggle switch)
        darkModeButton.setOnClickListener {
            darkModeSwitch.isChecked = !darkModeSwitch.isChecked
        }
        
        // Logout button click
        logoutButton.setOnClickListener {
            handleLogout()
        }
    }
    
    private fun handleLogout() {
        lifecycleScope.launch {
            try {
                // Clear session
                sessionDataStore.clearSession()
                
                // Navigate to LoginActivity
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                
                // Finish current activity
                activity?.finish()
                
                Log.d(TAG, "User logged out successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Error during logout: ${e.message}", e)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.currentUser.observe(viewLifecycleOwner, Observer { user ->
            user?.let {
                updateDisplay(user)
            }
        })

        viewModel.totalIntake.observe(viewLifecycleOwner, Observer { total ->
            updateStatsDisplay()
        })

        viewModel.activeDays.observe(viewLifecycleOwner, Observer {
            updateStatsDisplay()
        })

        viewModel.avgDaily.observe(viewLifecycleOwner, Observer {
            updateStatsDisplay()
        })

        viewModel.achievements.observe(viewLifecycleOwner, Observer {
            updateStatsDisplay()
        })

        viewModel.monthlyProgress.observe(viewLifecycleOwner, Observer { progressMap ->
            progressMap?.let {
                updateMonthlyProgress(it)
            }
        })

        viewModel.error.observe(viewLifecycleOwner, Observer { error ->
            error?.let {
                Log.d(TAG, "Message: $it")
            }
        })
    }

    private fun updateDisplay(user: com.example.bloom.domain.model.User) {
        userNameText.text = user.name
        userLevelText.text = "Level ${user.level} - ${user.levelTitle}"
        ageText.text = "${user.age ?: 0} ${getString(R.string.years)}"
        heightText.text = "${user.height ?: 0} ${getString(R.string.cm)}"
        weightText.text = "${user.weight ?: 0} ${getString(R.string.kg)}"
        goalText.text = "${user.dailyGoal}ml"
        
        updateStatsDisplay()
    }

    private fun updateStatsDisplay() {
        val totalIntake = viewModel.totalIntake.value ?: 0
        val daysActive = viewModel.activeDays.value ?: 0
        val avgDaily = viewModel.avgDaily.value ?: 0.0
        val achievements = viewModel.achievements.value ?: 0

        totalIntakeText.text = "${totalIntake / 1000}L"
        daysActiveText.text = daysActive.toString()
        avgDailyText.text = String.format("%.1fL", avgDaily)
        achievementsText.text = achievements.toString()
    }
    
    private fun updateMonthlyProgress(progressMap: Map<String, Int>) {
        // Map month names to their order (0-11) - same logic as StatsFragment
        val monthOrder = mapOf(
            "Jan" to 0, "Feb" to 1, "Mar" to 2, "Apr" to 3,
            "May" to 4, "Jun" to 5, "Jul" to 6, "Aug" to 7,
            "Sep" to 8, "Oct" to 9, "Nov" to 10, "Dec" to 11
        )
        
        // Sort months chronologically
        val months = progressMap.keys.sortedBy { monthOrder[it] ?: 12 }.takeLast(3)
        
        // Update month 1 (oldest of the 3)
        if (months.isNotEmpty()) {
            val month1 = months[0]
            month1Label.text = month1
            val progress1 = progressMap[month1] ?: 0
            progressMonth1.progress = progress1
            month1Percentage.text = "$progress1%"
            month1Container.visibility = View.VISIBLE
        } else {
            month1Container.visibility = View.GONE
        }
        
        // Update month 2 (middle)
        if (months.size >= 2) {
            val month2 = months[1]
            month2Label.text = month2
            val progress2 = progressMap[month2] ?: 0
            progressMonth2.progress = progress2
            month2Percentage.text = "$progress2%"
            month2Container.visibility = View.VISIBLE
        } else {
            month2Container.visibility = View.GONE
        }
        
        // Update month 3 (most recent)
        if (months.size >= 3) {
            val month3 = months[2]
            month3Label.text = month3
            val progress3 = progressMap[month3] ?: 0
            progressMonth3.progress = progress3
            month3Percentage.text = "$progress3%"
            month3Container.visibility = View.VISIBLE
        } else {
            month3Container.visibility = View.GONE
        }
    }

    private fun handleEditProfile() {
        Log.d(TAG, "Edit profile clicked")
        val user = viewModel.currentUser.value
        if (user == null) {
            Log.e(TAG, "User data not loaded")
            return
        }

        val dialog = EditProfileDialog.newInstance(
            name = user.name,
            age = user.age ?: 0,
            height = user.height ?: 0,
            weight = (user.weight ?: 0).toDouble(),
            goal = user.dailyGoal
        )
        
        dialog.onSaveListener = { name, ageValue, heightValue, weightValue, goalValue ->
            // Update user in database
            val updatedUser = user.copy(
                name = name,
                age = ageValue,
                height = heightValue,
                weight = weightValue.toInt(),
                dailyGoal = goalValue
            )
            
            viewModel.updateUser(updatedUser)
            // Refresh to reload updated data
            viewModel.refresh()
            Log.d(TAG, "Profile updated: $name, $ageValue, $heightValue, $weightValue, $goalValue")
        }
        
        dialog.show(childFragmentManager, "EditProfileDialog")
    }

    companion object {
        private const val TAG = "ProfileFragment"
    }
}

