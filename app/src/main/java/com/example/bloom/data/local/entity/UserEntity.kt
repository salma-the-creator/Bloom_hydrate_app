package com.example.bloom.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val email: String,
    val passwordHash: String, // Hashed password
    val birthday: Long? = null, // Birthday timestamp (milliseconds)
    val age: Int? = null,
    val height: Int? = null, // en cm
    val weight: Int? = null, // en kg
    val dailyGoal: Int = 2000, // en ml
    val level: Int = 1,
    val levelTitle: String = "Beginner",
    val createdAt: Long = System.currentTimeMillis()
)



