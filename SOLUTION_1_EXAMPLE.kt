// ============================================
// SOLUTION 1: Flow Observable dans Repository
// ============================================

// 1. Modifier WaterIntakeRepository pour exposer un Flow
// WaterIntakeRepository.kt (ajout)
fun observeTodayIntake(userId: Long): Flow<Int> {
    val today = getStartOfDayTimestamp()
    return waterIntakeDao.observeTodayIntakes(userId, today)
        .map { intakes -> intakes.sumOf { it.amount } }
        .distinctUntilChanged() // Évite les émissions inutiles
}

// 2. Modifier StatsViewModel pour observer automatiquement
// StatsViewModel.kt (modifications)
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class StatsViewModel(...) : ViewModel() {
    
    private fun loadWeekData(userId: Long) {
        viewModelScope.launch {
            try {
                val user = _currentUser.value
                val dailyGoalFinal = user?.dailyGoal ?: 2000
                
                val startOfWeek = waterIntakeRepository.getStartOfWeekTimestamp()
                val endOfWeek = waterIntakeRepository.getEndOfWeekTimestamp()
                
                // Observer les changements d'aujourd'hui
                waterIntakeRepository.observeTodayIntake(userId)
                    .onEach { todayTotal ->
                        // Recalculer les stats automatiquement quand l'eau est ajoutée
                        reloadWeekStatistics(userId, startOfWeek, endOfWeek, dailyGoalFinal)
                    }
                    .launchIn(viewModelScope)
                
                // Chargement initial
                reloadWeekStatistics(userId, startOfWeek, endOfWeek, dailyGoalFinal)
            } catch (e: Exception) {
                _error.value = "Erreur lors du chargement: ${e.message}"
            }
        }
    }
    
    private suspend fun reloadWeekStatistics(
        userId: Long, 
        startOfWeek: Long, 
        endOfWeek: Long, 
        dailyGoalFinal: Int
    ) {
        // ... logique de calcul des stats ...
    }
}

// 3. HomeFragment n'a besoin d'aucune modification
// L'observation est automatique !

// ============================================
// AVANTAGES:
// - Automatique et réactif
// - Pas besoin de refresh manuel
// - Basé sur Room Flow (standard Android)
// ============================================
// INCONVÉNIENTS:
// - Plus complexe
// - Nécessite Flow et coroutines
// ============================================










