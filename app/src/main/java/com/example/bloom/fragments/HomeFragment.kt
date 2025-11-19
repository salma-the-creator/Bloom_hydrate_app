package com.example.bloom.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.bumptech.glide.Glide
import com.example.bloom.R
import com.example.bloom.data.local.database.DatabaseModule
import com.example.bloom.dialogs.AiAssistantDialog
import com.example.bloom.presentation.viewmodel.HomeViewModel
import com.example.bloom.presentation.viewmodel.ViewModelFactory

class HomeFragment : Fragment() {

    private lateinit var progressBar: ProgressBar
    private lateinit var progressPercentage: TextView
    private lateinit var volumeDisplay: TextView
    private lateinit var remainingText: TextView
    private lateinit var remainingText2: TextView
    private lateinit var totalIntakeText: TextView
    private lateinit var add300mlButton: View
    private lateinit var add500mlButton: View

    private lateinit var searchBar: EditText
    private lateinit var aiButton: View
    private lateinit var aiGif: ImageView
    private lateinit var waterQualityButton: View

    private lateinit var waterGif: ImageView

    private val viewModel: HomeViewModel by viewModels {
        ViewModelFactory(DatabaseModule.getDatabase(requireContext()))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeViews(view)
        setupClickListeners()
        observeViewModel()
    }

    private fun initializeViews(view: View) {
        try {
            // *** HYDRATION UI ***
            progressBar = view.findViewById(R.id.progress_bar)
            progressPercentage = view.findViewById(R.id.progress_percentage)
            volumeDisplay = view.findViewById(R.id.volume_display)
            remainingText = view.findViewById(R.id.remaining_text)
            remainingText2 = view.findViewById(R.id.remaining_text2)
            totalIntakeText = view.findViewById(R.id.total_intake_text)
            add300mlButton = view.findViewById(R.id.add_300ml_button)
            add500mlButton = view.findViewById(R.id.add_500ml_button)

            // *** SEARCH + AI ***
            searchBar = view.findViewById(R.id.search_input)
            aiButton = view.findViewById(R.id.ai_button)
            aiGif = view.findViewById(R.id.ai_gif)

            // *** WATER QUALITY BUTTON ***
            waterQualityButton = view.findViewById(R.id.water_quality_button)

            // *** WATER GIF ***
            waterGif = view.findViewById(R.id.articleGif)

            // Load animated GIFs
            try {
                Glide.with(requireContext())
                    .asGif()
                    .load(R.drawable.water_anim)
                    .into(waterGif)

                // Load AI bot GIF with animation
                Glide.with(requireContext())
                    .asGif()
                    .load(R.drawable.ai_bot)
                    .into(aiGif)
                
                // Animate the GIF - exactly like ArticleAdapter
                aiGif.animate()
                    .alpha(1f)
                    .scaleX(1.3f)
                    .scaleY(1.3f)
                    .setDuration(600)
                    .start()

                // Animation on water GIF
                waterGif.animate()
                    .alpha(1f)
                    .scaleX(1.2f)
                    .scaleY(1.2f)
                    .setDuration(600)
                    .start()
            } catch (e: Exception) {
                Log.e(TAG, "Error loading GIFs: ${e.message}", e)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing views: ${e.message}", e)
        }
    }


    private fun setupClickListeners() {

        add300mlButton.setOnClickListener {
            viewModel.addWater(300)
        }

        add500mlButton.setOnClickListener {
            viewModel.addWater(500)
        }

        // AI Button → Open AI Assistant
        aiButton.setOnClickListener {
            try {
                val dialog = AiAssistantDialog.newInstance()
                dialog.show(childFragmentManager, "AiAssistantDialog")
            } catch (e: Exception) {
                Log.e(TAG, "Error showing AI dialog: ${e.message}", e)
            }
        }

        // Water Quality Button → Open Water Quality Activity
        waterQualityButton.setOnClickListener {
            try {
                val intent = android.content.Intent(requireContext(), com.example.bloom.WaterQualityActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Error opening Water Quality Activity: ${e.message}", e)
            }
        }
    }


    private fun observeViewModel() {

        viewModel.currentUser.observe(viewLifecycleOwner, Observer { user ->
            user?.let {
                Log.d(TAG, "User loaded: ${user.name}")
            }
        })

        viewModel.todayIntake.observe(viewLifecycleOwner, Observer {
            updateHydrationDisplay()
        })

        viewModel.todayProgress.observe(viewLifecycleOwner, Observer {
            updateHydrationDisplay()
        })

        viewModel.remaining.observe(viewLifecycleOwner, Observer {
            updateHydrationDisplay()
        })

        viewModel.error.observe(viewLifecycleOwner, Observer { msg ->
            msg?.let { Log.e(TAG, it) }
        })
    }


    private fun updateHydrationDisplay() {
        val intake = viewModel.todayIntake.value ?: 0
        val progress = viewModel.todayProgress.value ?: 0
        val remaining = viewModel.remaining.value ?: 0
        val user = viewModel.currentUser.value
        val goal = user?.dailyGoal ?: 2000

        progressBar.progress = progress
        progressPercentage.text = "$progress%"

        volumeDisplay.text = "${intake}ml / ${goal}ml"

        if (remaining > 0) {
            remainingText.text = "${remaining}ml to go!"
            remainingText2.text = "${remaining}ml"
        } else {
            remainingText.text = "Goal achieved! 🎉"
            remainingText2.text = "0ml"
        }

        totalIntakeText.text = "${intake}ml"
    }

    companion object {
        private const val TAG = "HomeFragment"
    }
}