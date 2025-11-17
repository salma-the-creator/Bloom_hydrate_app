package com.example.bloom

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.bloom.fragments.AwardsFragment
import com.example.bloom.fragments.BlogFragment
import com.example.bloom.fragments.HomeFragment
import com.example.bloom.fragments.ProfileFragment
import com.example.bloom.fragments.StatsFragment

class MainNavigationActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: View
    private lateinit var navHome: View
    private lateinit var navStats: View
    private lateinit var navSettings: View
    private lateinit var navBlog: View
    private lateinit var navProfile: View
    private var currentFragment: Fragment? = null
    private var currentItemId: Int = R.id.nav_home

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setupWindow()
        setContentView(R.layout.activity_main_navigation)
        setupWindowInsets()
        initializeViews()
        setupBottomNavigation()
        
        // Load Home fragment by default
        if (savedInstanceState == null) {
            loadFragment(HomeFragment(), R.id.nav_home, false)
        } else {
            // Restore selected item
            currentItemId = savedInstanceState.getInt("selected_item", R.id.nav_home)
            updateNavigationState(currentItemId)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("selected_item", currentItemId)
    }

    private fun setupWindow() {
        enableEdgeToEdge()
        
        window.apply {
            statusBarColor = android.graphics.Color.TRANSPARENT
            navigationBarColor = android.graphics.Color.TRANSPARENT
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        }
    }

    private fun setupWindowInsets() {
        try {
            val mainLayout = findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.main_navigation_container)
            ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(0, 0, 0, 0)
                insets
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting window insets: ${e.message}", e)
        }
    }

    private fun initializeViews() {
        bottomNavigation = findViewById(R.id.bottom_navigation)
        navHome = findViewById(R.id.nav_home)
        navStats = findViewById(R.id.nav_stats)
        navSettings = findViewById(R.id.nav_settings)
        navBlog = findViewById(R.id.nav_blog)
        navProfile = findViewById(R.id.nav_profile)
    }

    private fun setupBottomNavigation() {
        navHome.setOnClickListener {
            animateNavItemClick(navHome) {
                navigateToFragment(HomeFragment(), R.id.nav_home)
            }
        }

        navStats.setOnClickListener {
            animateNavItemClick(navStats) {
                navigateToFragment(StatsFragment(), R.id.nav_stats)
            }
        }

        navSettings.setOnClickListener {
            animateNavItemClick(navSettings) {
                navigateToFragment(AwardsFragment(), R.id.nav_settings)
            }
        }

        navBlog.setOnClickListener {
            animateNavItemClick(navBlog) {
                navigateToFragment(BlogFragment(), R.id.nav_blog)
            }
        }

        navProfile.setOnClickListener {
            animateNavItemClick(navProfile) {
                navigateToFragment(ProfileFragment(), R.id.nav_profile)
            }
        }

        // Set Home as selected by default
        updateNavigationState(R.id.nav_home)
    }
    
    private fun animateNavItemClick(item: View, onComplete: () -> Unit) {
        // Scale down animation (both X and Y)
        val scaleDownX = ObjectAnimator.ofFloat(item, "scaleX", 1.0f, 0.9f)
        val scaleDownY = ObjectAnimator.ofFloat(item, "scaleY", 1.0f, 0.9f)
        scaleDownX.duration = 100
        scaleDownY.duration = 100
        
        // Scale up animation (both X and Y)
        val scaleUpX = ObjectAnimator.ofFloat(item, "scaleX", 0.9f, 1.0f)
        val scaleUpY = ObjectAnimator.ofFloat(item, "scaleY", 0.9f, 1.0f)
        scaleUpX.duration = 150
        scaleUpY.duration = 150
        scaleUpX.startDelay = 100
        scaleUpY.startDelay = 100
        
        scaleDownX.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                scaleUpX.start()
                scaleUpY.start()
            }
        })
        
        scaleUpX.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                onComplete()
            }
        })
        
        scaleDownX.start()
        scaleDownY.start()
    }

    private fun navigateToFragment(fragment: Fragment, itemId: Int) {
        // Don't reload if already on this fragment
        if (itemId == currentItemId) {
            return
        }
        
        // Determine animation direction based on navigation order
        val shouldAnimateRight = itemId > currentItemId
        
        // Load fragment with smooth animation
        loadFragment(fragment, itemId, shouldAnimateRight)
        
        // Update navigation state
        updateNavigationState(itemId)
        currentItemId = itemId
    }

    private fun updateNavigationState(selectedItemId: Int) {
        // Reset all navigation items
        resetNavigationItem(navHome, R.drawable.ic_home, R.string.home, false)
        resetNavigationItem(navStats, R.drawable.ic_stats, R.string.stats, false)
        resetNavigationItem(navSettings, R.drawable.ic_settings, R.string.settings, false)
        resetNavigationItem(navBlog, R.drawable.ic_blog, R.string.blog, false)
        resetNavigationItem(navProfile, R.drawable.ic_profile, R.string.profile, false)

        // Set selected item as active
        when (selectedItemId) {
            R.id.nav_home -> setNavigationItemActive(navHome, R.drawable.ic_home, R.string.home)
            R.id.nav_stats -> setNavigationItemActive(navStats, R.drawable.ic_stats, R.string.stats)
            R.id.nav_settings -> setNavigationItemActive(navSettings, R.drawable.ic_settings, R.string.settings)
            R.id.nav_blog -> setNavigationItemActive(navBlog, R.drawable.ic_blog, R.string.blog)
            R.id.nav_profile -> setNavigationItemActive(navProfile, R.drawable.ic_profile, R.string.profile)
        }
    }

    private fun resetNavigationItem(item: View, iconRes: Int, textRes: Int, isActive: Boolean) {
        item.background = null
        val linearLayout = (item as? ViewGroup)?.getChildAt(0) as? android.widget.LinearLayout
        linearLayout?.let {
            val imageView = it.getChildAt(0) as? ImageView
            val textView = it.getChildAt(1) as? TextView
            
            imageView?.setImageResource(iconRes)
            imageView?.setColorFilter(getColor(if (isActive) R.color.white else R.color.placeholder_text))
            textView?.setTextColor(getColor(if (isActive) R.color.white else R.color.placeholder_text))
        }
    }

    private fun setNavigationItemActive(item: View, iconRes: Int, textRes: Int) {
        item.setBackgroundResource(R.drawable.nav_item_active)
        val linearLayout = (item as? ViewGroup)?.getChildAt(0) as? android.widget.LinearLayout
        linearLayout?.let {
            val imageView = it.getChildAt(0) as? ImageView
            val textView = it.getChildAt(1) as? TextView
            
            imageView?.setImageResource(iconRes)
            imageView?.setColorFilter(getColor(R.color.white))
            textView?.setTextColor(getColor(R.color.white))
        }
        
        // Animate the active state with a subtle scale (both X and Y)
        val scaleAnimX = ObjectAnimator.ofFloat(item, "scaleX", 1.0f, 1.05f, 1.0f)
        val scaleAnimY = ObjectAnimator.ofFloat(item, "scaleY", 1.0f, 1.05f, 1.0f)
        scaleAnimX.duration = 300
        scaleAnimY.duration = 300
        scaleAnimX.start()
        scaleAnimY.start()
    }

    private fun loadFragment(fragment: Fragment, itemId: Int, animateRight: Boolean) {
        val transaction = supportFragmentManager.beginTransaction()
        
        // Add smooth animations with enhanced transitions
        if (currentFragment != null) {
            if (animateRight) {
                // Slide from right to left (forward navigation)
                transaction.setCustomAnimations(
                    R.anim.slide_in_right,
                    R.anim.slide_out_left,
                    R.anim.slide_in_left,
                    R.anim.slide_out_right
                )
            } else {
                // Slide from left to right (backward navigation)
                transaction.setCustomAnimations(
                    R.anim.slide_in_left,
                    R.anim.slide_out_right,
                    R.anim.slide_in_right,
                    R.anim.slide_out_left
                )
            }
        } else {
            // First fragment - fade in with scale
            transaction.setCustomAnimations(
                R.anim.fade_in,
                R.anim.fade_out,
                R.anim.fade_in,
                R.anim.fade_out
            )
        }
        
        // Replace fragment - this ensures only one fragment is visible at a time
        // The bottom navigation bar remains fixed and visible
        transaction.replace(R.id.fragment_container, fragment, "fragment_$itemId")
        transaction.setReorderingAllowed(true)
        transaction.commit()
        
        currentFragment = fragment
    }

    companion object {
        private const val TAG = "MainNavigationActivity"
    }
}

