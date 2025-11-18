package com.example.bloom.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bloom.data.repository.UserRepository
import com.example.bloom.data.repository.WaterIntakeRepository
import com.example.bloom.domain.model.User
import com.example.bloom.domain.model.WaterIntake
import kotlinx.coroutines.launch

class HomeViewModel(
    private val userRepository: UserRepository,
    private val waterIntakeRepository: WaterIntakeRepository
) : ViewModel() {
    
    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser
    
    private val _todayIntake = MutableLiveData<Int>(0)
    val todayIntake: LiveData<Int> = _todayIntake
    
    private val _todayProgress = MutableLiveData<Int>(0)
    val todayProgress: LiveData<Int> = _todayProgress
    
    private val _remaining = MutableLiveData<Int>(0)
    val remaining: LiveData<Int> = _remaining
    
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
                    loadTodayIntake(user.id)
                }
            } catch (e: Exception) {
                _error.value = "Erreur lors du chargement: ${e.message}"
            }
        }
    }
    
    private fun loadTodayIntake(userId: Long) {
        viewModelScope.launch {
            try {
                val today = waterIntakeRepository.getStartOfDayTimestamp()
                val total = waterIntakeRepository.getTotalForDate(userId, today)
                
                val user = _currentUser.value
                val goal = user?.dailyGoal ?: 2000
                
                _todayIntake.value = total
                _remaining.value = (goal - total).coerceAtLeast(0)
                _todayProgress.value = if (goal > 0) {
                    ((total.toFloat() / goal) * 100).toInt().coerceIn(0, 100)
                } else {
                    0
                }
            } catch (e: Exception) {
                _error.value = "Erreur lors du chargement: ${e.message}"
            }
        }
    }
    
    fun addWater(amount: Int) {
        viewModelScope.launch {
            try {
                val user = _currentUser.value
                if (user == null) {
                    _error.value = "Utilisateur non trouvé"
                    return@launch
                }
                
                val today = waterIntakeRepository.getStartOfDayTimestamp()
                val intake = WaterIntake(
                    id = 0,
                    userId = user.id,
                    amount = amount,
                    date = today,
                    timestamp = System.currentTimeMillis()
                )
                
                waterIntakeRepository.insertIntake(intake)
                loadTodayIntake(user.id)
            } catch (e: Exception) {
                _error.value = "Erreur lors de l'ajout: ${e.message}"
            }
        }
    }
    
    fun refresh() {
        loadUserData()
    }
}





