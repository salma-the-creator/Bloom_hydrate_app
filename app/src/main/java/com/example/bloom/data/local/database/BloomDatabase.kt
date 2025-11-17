package com.example.bloom.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.bloom.data.local.dao.ReminderDao
import com.example.bloom.data.local.dao.UserDao
import com.example.bloom.data.local.dao.WaterIntakeDao
import com.example.bloom.data.local.entity.ReminderEntity
import com.example.bloom.data.local.entity.UserEntity
import com.example.bloom.data.local.entity.WaterIntakeEntity

@Database(
    entities = [
        UserEntity::class,
        WaterIntakeEntity::class,
        ReminderEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class BloomDatabase : RoomDatabase() {
    
    abstract fun userDao(): UserDao
    abstract fun waterIntakeDao(): WaterIntakeDao
    abstract fun reminderDao(): ReminderDao
    
    companion object {
        const val DATABASE_NAME = "bloom_database"
    }
}

