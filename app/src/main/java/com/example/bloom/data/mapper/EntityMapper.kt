package com.example.bloom.data.mapper

import com.example.bloom.data.local.entity.ReminderEntity
import com.example.bloom.data.local.entity.UserEntity
import com.example.bloom.data.local.entity.WaterIntakeEntity
import com.example.bloom.domain.model.Reminder
import com.example.bloom.domain.model.User
import com.example.bloom.domain.model.WaterIntake

object EntityMapper {
    
    fun UserEntity.toDomain(): User {
        return User(
            id = id,
            name = name,
            email = email,
            passwordHash = passwordHash,
            birthday = birthday,
            age = age,
            height = height,
            weight = weight,
            dailyGoal = dailyGoal,
            level = level,
            levelTitle = levelTitle,
            createdAt = createdAt
        )
    }
    
    fun User.toEntity(): UserEntity {
        return UserEntity(
            id = id,
            name = name,
            email = email,
            passwordHash = passwordHash,
            birthday = birthday,
            age = age,
            height = height,
            weight = weight,
            dailyGoal = dailyGoal,
            level = level,
            levelTitle = levelTitle,
            createdAt = createdAt
        )
    }
    
    fun WaterIntakeEntity.toDomain(): WaterIntake {
        return WaterIntake(
            id = id,
            userId = userId,
            amount = amount,
            date = date,
            timestamp = timestamp
        )
    }
    
    fun WaterIntake.toEntity(): WaterIntakeEntity {
        return WaterIntakeEntity(
            id = id,
            userId = userId,
            amount = amount,
            date = date,
            timestamp = timestamp
        )
    }
    
    fun ReminderEntity.toDomain(): Reminder {
        return Reminder(
            id = id,
            hour = hour,
            minute = minute,
            isEnabled = isEnabled,
            message = message,
            workRequestId = workRequestId
        )
    }
    
    fun Reminder.toEntity(): ReminderEntity {
        return ReminderEntity(
            id = id,
            hour = hour,
            minute = minute,
            isEnabled = isEnabled,
            message = message,
            workRequestId = workRequestId
        )
    }
}



