package com.example.bloom.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bloom.data.local.dao.DailyTotal
import com.example.bloom.data.repository.UserRepository
import com.example.bloom.data.repository.WaterIntakeRepository
import com.example.bloom.domain.model.User
import kotlinx.coroutines.launch
import java.util.Calendar

class StatsViewModel(
    private val userRepository: UserRepository,
    private val waterIntakeRepository: WaterIntakeRepository
) : ViewModel() {
    
    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser
    
    private val _isWeekSelected = MutableLiveData<Boolean>(true)
    val isWeekSelected: LiveData<Boolean> = _isWeekSelected
    
    private val _weeklyData = MutableLiveData<List<DailyTotal>>()
    val weeklyData: LiveData<List<DailyTotal>> = _weeklyData
    
    private val _averageIntake = MutableLiveData<Double>(0.0)
    val averageIntake: LiveData<Double> = _averageIntake
    
    private val _progress = MutableLiveData<Double>(0.0)
    val progress: LiveData<Double> = _progress
    
    private val _activeDays = MutableLiveData<Int>(0)
    val activeDays: LiveData<Int> = _activeDays
    
    private val _bestDay = MutableLiveData<Pair<String, Int>?>()
    val bestDay: LiveData<Pair<String, Int>?> = _bestDay
    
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
                    if (_isWeekSelected.value == true) {
                        loadWeekData(user.id)
                    } else {
                        loadMonthData(user.id)
                    }
                    loadMonthlyProgress(user.id)
                }
            } catch (e: Exception) {
                _error.value = "Erreur lors du chargement: ${e.message}"
            }
        }
    }
    
    fun selectWeek() {
        _isWeekSelected.value = true
        val user = _currentUser.value
        if (user != null) {
            loadWeekData(user.id)
        }
    }
    
    fun selectMonth() {
        _isWeekSelected.value = false
        val user = _currentUser.value
        if (user != null) {
            loadMonthData(user.id)
        }
    }
    
    private fun loadWeekData(userId: Long) {
        viewModelScope.launch {
            try {
                val calendar = Calendar.getInstance()
                val startOfWeek = waterIntakeRepository.getStartOfWeekTimestamp()
                val endOfWeek = waterIntakeRepository.getEndOfWeekTimestamp()
                
                val dailyTotals = waterIntakeRepository.getDailyTotalsForWeek(userId, startOfWeek, endOfWeek)
                _weeklyData.value = dailyTotals
                
                val average = waterIntakeRepository.getAverageForDateRange(userId, startOfWeek, endOfWeek)
                _averageIntake.value = average
                
                // Calculer le progrès automatiquement (comparaison avec la semaine précédente)
                val previousWeekStart = startOfWeek - (7 * 24 * 60 * 60 * 1000L)
                val previousWeekEnd = startOfWeek - 1
                val previousAverage = waterIntakeRepository.getAverageForDateRange(userId, previousWeekStart, previousWeekEnd)
                
                // Calcul automatique du progress
                if (previousAverage > 0) {
                    val progressPercent = ((average - previousAverage) / previousAverage) * 100
                    _progress.value = progressPercent
                } else if (average > 0) {
                    // Si pas de données précédentes mais des données actuelles, progress = 100%
                    _progress.value = 100.0
                } else {
                    // Pas de données du tout
                    _progress.value = 0.0
                }
                
                // Trouver le meilleur jour de la semaine
                val best = dailyTotals.maxByOrNull { it.total }
                if (best != null && best.total > 0) {
                    val dayName = getDayName(best.date)
                    _bestDay.value = Pair(dayName, best.total)
                } else {
                    // Si pas de données, mettre null
                    _bestDay.value = null
                }
                
                val activeDaysCount = waterIntakeRepository.getActiveDaysCount(userId)
                _activeDays.value = activeDaysCount
            } catch (e: Exception) {
                _error.value = "Erreur lors du chargement: ${e.message}"
            }
        }
    }
    
    private fun loadMonthData(userId: Long) {
        viewModelScope.launch {
            try {
                val calendar = Calendar.getInstance()
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfMonth = calendar.timeInMillis
                
                calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                calendar.set(Calendar.MILLISECOND, 999)
                val endOfMonth = calendar.timeInMillis
                
                val dailyTotals = waterIntakeRepository.getDailyTotalsForWeek(userId, startOfMonth, endOfMonth)
                _weeklyData.value = dailyTotals
                
                val average = waterIntakeRepository.getAverageForDateRange(userId, startOfMonth, endOfMonth)
                _averageIntake.value = average
                
                // Calculer le progrès automatiquement (comparaison avec le mois précédent)
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.add(Calendar.MONTH, -1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val previousMonthStart = calendar.timeInMillis
                
                calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                calendar.set(Calendar.MILLISECOND, 999)
                val previousMonthEnd = calendar.timeInMillis
                val previousAverage = waterIntakeRepository.getAverageForDateRange(userId, previousMonthStart, previousMonthEnd)
                
                // Calcul automatique du progress
                if (previousAverage > 0) {
                    val progressPercent = ((average - previousAverage) / previousAverage) * 100
                    _progress.value = progressPercent
                } else if (average > 0) {
                    // Si pas de données précédentes mais des données actuelles, progress = 100%
                    _progress.value = 100.0
                } else {
                    // Pas de données du tout
                    _progress.value = 0.0
                }
                
                // Trouver le meilleur jour du mois entier
                val monthBest = dailyTotals.maxByOrNull { it.total }
                if (monthBest != null && monthBest.total > 0) {
                    val dayName = getDayName(monthBest.date)
                    _bestDay.value = Pair(dayName, monthBest.total)
                } else {
                    // Si pas de données, mettre null
                    _bestDay.value = null
                }
                
                val activeDaysCount = waterIntakeRepository.getActiveDaysCount(userId)
                _activeDays.value = activeDaysCount
            } catch (e: Exception) {
                _error.value = "Erreur lors du chargement: ${e.message}"
            }
        }
    }
    
    private fun getDayName(timestamp: Long): String {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        return when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Lundi"
            Calendar.TUESDAY -> "Mardi"
            Calendar.WEDNESDAY -> "Mercredi"
            Calendar.THURSDAY -> "Jeudi"
            Calendar.FRIDAY -> "Vendredi"
            Calendar.SATURDAY -> "Samedi"
            Calendar.SUNDAY -> "Dimanche"
            else -> ""
        }
    }
    
    private fun loadMonthlyProgress(userId: Long) {
        viewModelScope.launch {
            try {
                val progressMap = mutableMapOf<String, Int>()
                
                // Calculer pour les 3 derniers mois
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
    
    fun refresh() {
        loadUserData()
    }
}


