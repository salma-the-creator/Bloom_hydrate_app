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

class AwardsViewModel(
    private val userRepository: UserRepository,
    private val waterIntakeRepository: WaterIntakeRepository
) : ViewModel() {
    
    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser
    
    private val _history = MutableLiveData<List<WaterIntake>>(emptyList())
    val history: LiveData<List<WaterIntake>> = _history
    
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
                    loadHistory(user.id)
                }
            } catch (e: Exception) {
                _error.value = "Erreur lors du chargement: ${e.message}"
            }
        }
    }
    
    private fun loadHistory(userId: Long) {
        viewModelScope.launch {
            try {
                val intakes = waterIntakeRepository.getAllIntakes(userId)
                _history.value = intakes
            } catch (e: Exception) {
                _error.value = "Erreur lors du chargement de l'historique: ${e.message}"
            }
        }
    }
    
    fun refresh() {
        loadUserData()
    }
}

