package com.example.bloom.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val hour: Int, // 0-23
    val minute: Int, // 0-59
    val isEnabled: Boolean = true,
    val message: String = "N'oubliez pas de boire de l'eau! 💧",
    val workRequestId: String? = null // ID du WorkRequest pour pouvoir l'annuler
)





