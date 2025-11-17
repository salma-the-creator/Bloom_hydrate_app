package com.example.bloom.data.repository

import com.example.bloom.data.local.dao.UserDao
import com.example.bloom.data.local.database.BloomDatabase
import com.example.bloom.data.mapper.EntityMapper.toDomain
import com.example.bloom.data.mapper.EntityMapper.toEntity
import com.example.bloom.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepository(private val database: BloomDatabase) {
    
    private val userDao: UserDao = database.userDao()
    
    fun getCurrentUser(): Flow<User?> {
        return userDao.getCurrentUser().map { it?.toDomain() }
    }
    
    suspend fun getCurrentUserSuspend(): User? {
        return userDao.getCurrentUserSuspend()?.toDomain()
    }
    
    suspend fun getUserByEmail(email: String): User? {
        return userDao.getUserByEmail(email)?.toDomain()
    }
    
    suspend fun emailExists(email: String): Boolean {
        return userDao.emailExists(email)
    }
    
    suspend fun login(email: String, passwordHash: String): User? {
        return userDao.login(email, passwordHash)?.toDomain()
    }
    
    suspend fun insertUser(user: User): Long {
        return userDao.insertUser(user.toEntity())
    }
    
    suspend fun updateUser(user: User) {
        userDao.updateUser(user.toEntity())
    }
    
    suspend fun updateDailyGoal(userId: Long, goal: Int) {
        userDao.updateDailyGoal(userId, goal)
    }
    
    suspend fun updateLevel(userId: Long, level: Int, title: String) {
        userDao.updateLevel(userId, level, title)
    }
    
    suspend fun deleteUser(user: User) {
        userDao.deleteUser(user.toEntity())
    }
}



