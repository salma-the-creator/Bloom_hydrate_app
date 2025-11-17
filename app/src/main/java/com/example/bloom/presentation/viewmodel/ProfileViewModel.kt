package com.example.bloom.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bloom.data.repository.UserRepository
import com.example.bloom.data.repository.WaterIntakeRepository
import com.example.bloom.domain.model.User
import kotlinx.coroutines.launch
import java.util.Calendar

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val waterIntakeRepository: WaterIntakeRepository
) : ViewModel() {
    
    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser
    
    private val _totalIntake = MutableLiveData<Int>(0)
    val totalIntake: LiveData<Int> = _totalIntake
    
    private val _activeDays = MutableLiveData<Int>(0)
    val activeDays: LiveData<Int> = _activeDays
    
    private val _avgDaily = MutableLiveData<Double>(0.0)
    val avgDaily: LiveData<Double> = _avgDaily
    
    private val _achievements = MutableLiveData<Int>(0)
    val achievements: LiveData<Int> = _achievements
    
    private val _monthlyProgress = MutableLiveData<Map<String, Int>>()
    val monthlyProgress: LiveData<Map<String, Int>> = _monthlyProgress
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    init {
        loadUserData()
    }
    
    private fun loadUserData() {
        viewModelScope.launch {
            try {
                val user = userRepository.getCurrentUserSuspend()
                _currentUser.value = user
                
                if (user != null) {
                    loadUserStats(user.id)
                    loadMonthlyProgress(user.id)
                }
            } catch (e: Exception) {
                _error.value = "Erreur lors du chargement: ${e.message}"
            }
        }
    }
    
    private fun loadUserStats(userId: Long) {
        viewModelScope.launch {
            try {
                val total = waterIntakeRepository.getTotalIntake(userId)
                _totalIntake.value = total
                
                val activeDaysCount = waterIntakeRepository.getActiveDaysCount(userId)
                _activeDays.value = activeDaysCount
                
                // Calculer la moyenne quotidienne (sur tous les jours actifs)
                if (activeDaysCount > 0) {
                    val avg = (total.toDouble() / activeDaysCount) / 1000.0 // Convertir en litres
                    _avgDaily.value = avg
                }
                
                // TODO: Calculer les achievements basés sur les milestones
                _achievements.value = calculateAchievements(userId)
            } catch (e: Exception) {
                _error.value = "Erreur lors du chargement: ${e.message}"
            }
        }
    }
    
    private suspend fun calculateAchievements(userId: Long): Int {
        // Logique simple pour calculer les achievements
        // Vous pouvez améliorer cela avec une vraie table d'achievements
        var count = 0
        
        val activeDays = waterIntakeRepository.getActiveDaysCount(userId)
        if (activeDays >= 7) count++ // 7 Day Streak
        if (activeDays >= 30) count++ // Goal Crusher
        if (activeDays >= 50) count++ // Hydration Master
        
        val total = waterIntakeRepository.getTotalIntake(userId)
        if (total >= 50000) count++ // 50L total
        
        return count
    }
    
    private fun loadMonthlyProgress(userId: Long) {
        viewModelScope.launch {
            try {
                val progressMap = mutableMapOf<String, Int>()
                
                // Calculer pour les 3 derniers mois (même logique que StatsViewModel)
                for (i in 2 downTo 0) {
                    val calendar = Calendar.getInstance()
                    calendar.add(Calendar.MONTH, -i)
                    calendar.set(Calendar.DAY_OF_MONTH, 1)
                    calendar.set(Calendar.HOUR_OF_DAY, 0)
                    calendar.set(Calendar.MINUTE, 0)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)
                    val startOfMonth = calendar.timeInMillis
                    
                    val lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
                    calendar.set(Calendar.DAY_OF_MONTH, lastDay)
                    calendar.set(Calendar.HOUR_OF_DAY, 23)
                    calendar.set(Calendar.MINUTE, 59)
                    calendar.set(Calendar.SECOND, 59)
                    calendar.set(Calendar.MILLISECOND, 999)
                    val endOfMonth = calendar.timeInMillis
                    
                    val total = waterIntakeRepository.getTotalForDateRange(userId, startOfMonth, endOfMonth)
                    val user = _currentUser.value
                    val goal = user?.dailyGoal ?: 2000
                    val daysInMonth = lastDay
                    val expectedTotal = goal * daysInMonth
                    
                    val percentage = if (expectedTotal > 0) {
                        ((total.toFloat() / expectedTotal) * 100).toInt().coerceIn(0, 100)
                    } else {
                        0
                    }
                    
                    // Gérer tous les mois (même logique que StatsViewModel)
                    val monthName = when (calendar.get(Calendar.MONTH)) {
                        Calendar.JANUARY -> "Jan"
                        Calendar.FEBRUARY -> "Feb"
                        Calendar.MARCH -> "Mar"
                        Calendar.APRIL -> "Apr"
                        Calendar.MAY -> "May"
                        Calendar.JUNE -> "Jun"
                        Calendar.JULY -> "Jul"
                        Calendar.AUGUST -> "Aug"
                        Calendar.SEPTEMBER -> "Sep"
                        Calendar.OCTOBER -> "Oct"
                        Calendar.NOVEMBER -> "Nov"
                        Calendar.DECEMBER -> "Dec"
                        else -> ""
                    }
                    
                    if (monthName.isNotEmpty()) {
                        progressMap[monthName] = percentage
                    }
                }
                
                _monthlyProgress.value = progressMap
            } catch (e: Exception) {
                _error.value = "Erreur lors du chargement: ${e.message}"
            }
        }
    }
    
    fun updateUser(user: User) {
        viewModelScope.launch {
            try {
                userRepository.updateUser(user)
                _currentUser.value = user
            } catch (e: Exception) {
                _error.value = "Erreur lors de la mise à jour: ${e.message}"
            }
        }
    }
    
    fun refresh() {
        loadUserData()
    }
}


