package com.example.bloom.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bloom.data.local.database.BloomDatabase
import com.example.bloom.data.repository.ReminderRepository
import com.example.bloom.data.repository.UserRepository
import com.example.bloom.data.repository.WaterIntakeRepository

class ViewModelFactory(
    private val database: BloomDatabase
) : ViewModelProvider.Factory {
    
    private val userRepository by lazy { UserRepository(database) }
    private val waterIntakeRepository by lazy { WaterIntakeRepository(database) }
    private val reminderRepository by lazy { ReminderRepository(database) }
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(userRepository, waterIntakeRepository) as T
            }
            modelClass.isAssignableFrom(StatsViewModel::class.java) -> {
                StatsViewModel(userRepository, waterIntakeRepository) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(userRepository, waterIntakeRepository) as T
            }
            modelClass.isAssignableFrom(AwardsViewModel::class.java) -> {
                AwardsViewModel(userRepository, waterIntakeRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}




