// ============================================
// SOLUTION 3: Shared ViewModel avec LiveData
// ============================================

// 1. Créer un ViewModel partagé pour la communication
// SharedStatsViewModel.kt
package com.example.bloom.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SharedStatsViewModel : ViewModel() {
    private val _refreshTrigger = MutableLiveData<Unit>()
    val refreshTrigger: LiveData<Unit> = _refreshTrigger
    
    fun triggerRefresh() {
        _refreshTrigger.value = Unit
    }
}

// 2. Modifier HomeFragment pour notifier
// HomeFragment.kt (modifications)
class HomeFragment : Fragment() {
    private val viewModel: HomeViewModel by viewModels { ... }
    
    // Ajouter le ViewModel partagé
    private val sharedViewModel: SharedStatsViewModel by activityViewModels()
    
    private fun setupClickListeners() {
        add250mlButton.setOnClickListener {
            viewModel.addWater(250)
            // Notifier StatsFragment via le ViewModel partagé
            sharedViewModel.triggerRefresh()
        }
        
        add500mlButton.setOnClickListener {
            viewModel.addWater(500)
            sharedViewModel.triggerRefresh()
        }
    }
}

// 3. Modifier StatsFragment pour écouter
// StatsFragment.kt (modifications)
class StatsFragment : Fragment() {
    private val viewModel: StatsViewModel by activityViewModels { ... }
    
    // Ajouter le ViewModel partagé
    private val sharedViewModel: SharedStatsViewModel by activityViewModels()
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        setupClickListeners()
        observeViewModel()
        
        // Observer le trigger de refresh
        sharedViewModel.refreshTrigger.observe(viewLifecycleOwner) {
            viewModel.refresh()
        }
    }
}

// ============================================
// AVANTAGES:
// - Simple et natif Android
// - Pas de dépendances externes
// - Déjà partiellement implémenté avec activityViewModels
// - Facile à maintenir
// ============================================










