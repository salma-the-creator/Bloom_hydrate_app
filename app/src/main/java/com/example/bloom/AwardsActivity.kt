package com.example.bloom

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.bloom.fragments.AwardsFragment

class AwardsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setupWindow()
        setContentView(R.layout.activity_fragment_container)
        setupWindowInsets()
        
        // Load AwardsFragment
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AwardsFragment())
                .commit()
        }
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
            val mainLayout = findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.fragment_container_layout)
            ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(0, 0, 0, 0)
                insets
            }
        } catch (e: Exception) {
            // Ignore
        }
    }
}




