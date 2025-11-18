package com.example.bloom.data.local.database

import android.content.Context
import androidx.room.Room

object DatabaseModule {
    
    @Volatile
    private var INSTANCE: BloomDatabase? = null
    
    fun getDatabase(context: Context): BloomDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                BloomDatabase::class.java,
                BloomDatabase.DATABASE_NAME
            )
                .fallbackToDestructiveMigration() // Pour le développement
                .build()
            INSTANCE = instance
            instance
        }
    }
}





