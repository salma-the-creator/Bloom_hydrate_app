package com.example.bloom.data.local.dao

import androidx.room.*
import com.example.bloom.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    
    @Query("SELECT * FROM users LIMIT 1")
    fun getCurrentUser(): Flow<UserEntity?>
    
    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getCurrentUserSuspend(): UserEntity?
    
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?
    
    @Query("SELECT COUNT(*) > 0 FROM users WHERE email = :email")
    suspend fun emailExists(email: String): Boolean
    
    @Query("SELECT * FROM users WHERE email = :email AND passwordHash = :passwordHash LIMIT 1")
    suspend fun login(email: String, passwordHash: String): UserEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long
    
    @Update
    suspend fun updateUser(user: UserEntity)
    
    @Query("UPDATE users SET dailyGoal = :goal WHERE id = :userId")
    suspend fun updateDailyGoal(userId: Long, goal: Int)
    
    @Query("UPDATE users SET level = :level, levelTitle = :title WHERE id = :userId")
    suspend fun updateLevel(userId: Long, level: Int, title: String)
    
    @Delete
    suspend fun deleteUser(user: UserEntity)
}



