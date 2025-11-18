package com.example.bloom.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.bloom.R
import com.example.bloom.adapters.HistoryAdapter
import com.example.bloom.data.local.database.DatabaseModule
import com.example.bloom.presentation.viewmodel.AwardsViewModel
import com.example.bloom.presentation.viewmodel.ViewModelFactory

class AwardsFragment : Fragment() {

    private lateinit var levelText: TextView
    private lateinit var mainAwardTitle: TextView
    private lateinit var mainAwardProgress: TextView
    private lateinit var historyRecycler: RecyclerView
    private lateinit var historyAdapter: HistoryAdapter

    private val viewModel: AwardsViewModel by viewModels {
        ViewModelFactory(DatabaseModule.getDatabase(requireContext()))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_awards, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        setupRecyclerView()
        observeViewModel()
        updateDisplay()
    }

    private fun initializeViews(view: View) {
        levelText = view.findViewById(R.id.level_text)
        mainAwardTitle = view.findViewById(R.id.main_award_title)
        mainAwardProgress = view.findViewById(R.id.main_award_progress)
        historyRecycler = view.findViewById(R.id.history_recycler)
        
        // Load and animate articleGif like in blog
        val articleGif = view.findViewById<ImageView>(R.id.articleGif)
        articleGif?.let {
            // Load GIF animation with Glide
            Glide.with(requireContext())
                .asGif()
                .load(R.drawable.water_anim)
                .into(it)
            
            // Animate the GIF
            it.animate()
                .alpha(1f)
                .scaleX(1.3f)
                .scaleY(1.3f)
                .setDuration(600)
                .start()
        }

        Log.d(TAG, "Views initialized successfully")
    }

    private fun setupRecyclerView() {
        historyAdapter = HistoryAdapter()
        historyRecycler.layoutManager = LinearLayoutManager(requireContext())
        historyRecycler.adapter = historyAdapter
    }

    private fun observeViewModel() {
        viewModel.history.observe(viewLifecycleOwner, Observer { intakes ->
            historyAdapter.updateIntakes(intakes)
            Log.d(TAG, "History updated: ${intakes.size} items")
        })

        viewModel.error.observe(viewLifecycleOwner, Observer { error ->
            error?.let {
                Log.e(TAG, "Error: $it")
            }
        })
    }

    private fun updateDisplay() {
        // Update level text
        levelText.text = getString(R.string.level)

        // Update main award progress
        mainAwardProgress.text = getString(R.string.levels_completed)
    }

    companion object {
        private const val TAG = "AwardsFragment"
    }
}

