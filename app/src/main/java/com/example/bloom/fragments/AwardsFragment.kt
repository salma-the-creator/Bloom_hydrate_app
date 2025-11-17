package com.example.bloom.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.bloom.R

class AwardsFragment : Fragment() {

    private lateinit var levelText: TextView
    private lateinit var mainAwardTitle: TextView
    private lateinit var mainAwardProgress: TextView

    // Award data
    private val currentLevel = 4
    private val maxLevel = 10
    private val waterWarriorProgress = 4
    private val waterWarriorMax = 10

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
        updateDisplay()
    }

    private fun initializeViews(view: View) {
        levelText = view.findViewById(R.id.level_text)
        mainAwardTitle = view.findViewById(R.id.main_award_title)
        mainAwardProgress = view.findViewById(R.id.main_award_progress)
        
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

