package com.example.bloom

import android.app.Application
import com.example.bloom.data.local.database.BloomDatabase
import com.example.bloom.data.local.database.DatabaseModule

class BloomApplication : Application() {
    
    val database: BloomDatabase by lazy {
        DatabaseModule.getDatabase(this)
    }
    
    override fun onCreate() {
        super.onCreate()
        // Apply saved theme preference
        com.example.bloom.util.ThemeManager.applyTheme(this)
    }
}


