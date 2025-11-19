# Solutions Alternatives pour Synchroniser les Statistiques

Voici plusieurs approches pour synchroniser les données entre HomeFragment et StatsFragment :

## Solution 1: Flow Observable dans Repository (Reactive)

**Avantage**: Automatique, réactif, pas besoin de refresh manuel
**Inconvénient**: Plus complexe, nécessite Flow

```kotlin
// WaterIntakeRepository.kt
fun observeTodayIntake(userId: Long): Flow<Int> {
    val today = getStartOfDayTimestamp()
    return waterIntakeDao.observeTodayIntakes(userId, today)
        .map { intakes -> intakes.sumOf { it.amount } }
}

// StatsViewModel.kt
private fun loadWeekData(userId: Long) {
    viewModelScope.launch {
        // Observer les changements automatiquement
        waterIntakeRepository.observeTodayIntake(userId)
            .collect { todayTotal ->
                // Recalculer les stats quand les données changent
                reloadWeekStatistics(userId)
            }
    }
}
```

---

## Solution 2: Event Bus / SingleLiveEvent

**Avantage**: Découplé, simple à utiliser
**Inconvénient**: Nécessite une dépendance externe ou implémentation custom

```kotlin
// EventBus.kt (singleton)
object WaterIntakeEventBus {
    private val _events = MutableSharedFlow<WaterIntakeEvent>()
    val events = _events.asSharedFlow()
    
    suspend fun emit(event: WaterIntakeEvent) {
        _events.emit(event)
    }
}

sealed class WaterIntakeEvent {
    data class WaterAdded(val amount: Int, val userId: Long) : WaterIntakeEvent()
}

// HomeViewModel.kt
fun addWater(amount: Int) {
    viewModelScope.launch {
        // ... insert into database ...
        WaterIntakeEventBus.emit(WaterIntakeEvent.WaterAdded(amount, user.id))
    }
}

// StatsViewModel.kt
init {
    viewModelScope.launch {
        WaterIntakeEventBus.events.collect { event ->
            when (event) {
                is WaterIntakeEvent.WaterAdded -> {
                    if (event.userId == _currentUser.value?.id) {
                        refresh()
                    }
                }
            }
        }
    }
}
```

---

## Solution 3: Shared ViewModel avec LiveData

**Avantage**: Simple, natif Android, pas de dépendances
**Inconvénient**: Nécessite que les fragments partagent le même ViewModel

```kotlin
// SharedStatsViewModel.kt (dans activity scope)
class SharedStatsViewModel : ViewModel() {
    private val _refreshTrigger = MutableLiveData<Unit>()
    val refreshTrigger: LiveData<Unit> = _refreshTrigger
    
    fun triggerRefresh() {
        _refreshTrigger.value = Unit
    }
}

// HomeFragment.kt
private val sharedViewModel: SharedStatsViewModel by activityViewModels()

private fun setupClickListeners() {
    add250mlButton.setOnClickListener {
        viewModel.addWater(250)
        sharedViewModel.triggerRefresh() // Notifier StatsFragment
    }
}

// StatsFragment.kt
private val sharedViewModel: SharedStatsViewModel by activityViewModels()

override fun onViewCreated(...) {
    // Observer le trigger de refresh
    sharedViewModel.refreshTrigger.observe(viewLifecycleOwner) {
        viewModel.refresh()
    }
}
```

---

## Solution 4: Room Database avec Flow (Reactive Database)

**Avantage**: Automatique, basé sur Room, très réactif
**Inconvénient**: Peut être trop réactif (se déclenche sur tous les changements)

```kotlin
// WaterIntakeDao.kt
@Query("SELECT * FROM water_intakes WHERE userId = :userId ORDER BY timestamp DESC LIMIT 1")
fun observeLatestIntake(userId: Long): Flow<WaterIntakeEntity?>

// StatsViewModel.kt
private fun loadWeekData(userId: Long) {
    viewModelScope.launch {
        // Observer le dernier ajout
        waterIntakeRepository.observeLatestIntake(userId)
            .collect { latestIntake ->
                if (latestIntake != null) {
                    // Recalculer les stats
                    reloadWeekStatistics(userId)
                }
            }
    }
}
```

---

## Solution 5: Callback Interface

**Avantage**: Simple, explicite, contrôle total
**Inconvénient**: Couplage entre fragments, nécessite une interface

```kotlin
// StatsRefreshListener.kt
interface StatsRefreshListener {
    fun onWaterIntakeAdded(amount: Int)
}

// MainNavigationActivity.kt
class MainNavigationActivity : AppCompatActivity(), StatsRefreshListener {
    private var statsFragment: StatsFragment? = null
    
    override fun onWaterIntakeAdded(amount: Int) {
        statsFragment?.refreshStats()
    }
    
    fun setStatsFragment(fragment: StatsFragment) {
        statsFragment = fragment
    }
}

// HomeFragment.kt
private fun setupClickListeners() {
    add250mlButton.setOnClickListener {
        viewModel.addWater(250)
        (activity as? StatsRefreshListener)?.onWaterIntakeAdded(250)
    }
}

// StatsFragment.kt
fun refreshStats() {
    viewModel.refresh()
}
```

---

## Solution 6: BroadcastReceiver Local

**Avantage**: Découplé, standard Android
**Inconvénient**: Plus lourd, nécessite un BroadcastReceiver

```kotlin
// WaterIntakeBroadcastReceiver.kt
class WaterIntakeBroadcastReceiver(
    private val onWaterAdded: () -> Unit
) : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "com.example.bloom.WATER_ADDED") {
            onWaterAdded()
        }
    }
}

// HomeViewModel.kt
fun addWater(amount: Int) {
    viewModelScope.launch {
        // ... insert into database ...
        context.sendBroadcast(Intent("com.example.bloom.WATER_ADDED"))
    }
}

// StatsFragment.kt
private val receiver = WaterIntakeBroadcastReceiver {
    viewModel.refresh()
}

override fun onResume() {
    super.onResume()
    registerReceiver(receiver, IntentFilter("com.example.bloom.WATER_ADDED"))
}

override fun onPause() {
    super.onPause()
    unregisterReceiver(receiver)
}
```

---

## Solution 7: MediatorLiveData (Combine Sources)

**Avantage**: Combine plusieurs sources de données
**Inconvénient**: Plus complexe, nécessite LiveData

```kotlin
// StatsViewModel.kt
private val _combinedTrigger = MediatorLiveData<Unit>()

init {
    // Observer les changements de todayIntake depuis HomeViewModel
    val homeViewModel = // obtenir depuis activity
    _combinedTrigger.addSource(homeViewModel.todayIntake) {
        refresh()
    }
}
```

---

## Solution 8: Repository avec Cache et Invalidation

**Avantage**: Contrôle du cache, performance optimisée
**Inconvénient**: Plus complexe à maintenir

```kotlin
// WaterIntakeRepository.kt
private var cacheInvalidated = false

fun invalidateCache() {
    cacheInvalidated = true
}

suspend fun getWeeklyTotal(userId: Long, start: Long, end: Long): Int {
    if (cacheInvalidated) {
        // Recalculer depuis la base
        cacheInvalidated = false
    }
    // ... return cached or fresh data
}

// HomeViewModel.kt
fun addWater(amount: Int) {
    viewModelScope.launch {
        waterIntakeRepository.insertIntake(intake)
        waterIntakeRepository.invalidateCache() // Invalider le cache
    }
}
```

---

## Recommandation

**Pour votre cas, je recommande la Solution 3 (Shared ViewModel)** car :
- ✅ Simple à implémenter
- ✅ Pas de dépendances externes
- ✅ Utilise les APIs natives Android
- ✅ Facile à maintenir
- ✅ Déjà partiellement implémenté avec `activityViewModels`

**Alternative**: Solution 1 (Flow Observable) si vous voulez une approche plus réactive et automatique.










