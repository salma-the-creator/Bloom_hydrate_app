package com.example.bloom.data.repository

import com.example.bloom.data.local.dao.DailyTotal
import com.example.bloom.data.local.dao.WaterIntakeDao
import com.example.bloom.data.local.database.BloomDatabase
import com.example.bloom.data.mapper.EntityMapper.toDomain
import com.example.bloom.data.mapper.EntityMapper.toEntity
import com.example.bloom.domain.model.WaterIntake
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

class WaterIntakeRepository(private val database: BloomDatabase) {
    
    private val waterIntakeDao: WaterIntakeDao = database.waterIntakeDao()
    
    suspend fun insertIntake(intake: WaterIntake): Long {
        return waterIntakeDao.insertIntake(intake.toEntity())
    }
    
    fun getIntakesForDate(userId: Long, date: Long): Flow<List<WaterIntake>> {
        return waterIntakeDao.getIntakesForDate(userId, date)
            .map { list -> list.map { it.toDomain() } }
    }
    
    suspend fun getIntakesForDateSuspend(userId: Long, date: Long): List<WaterIntake> {
        return waterIntakeDao.getIntakesForDateSuspend(userId, date)
            .map { it.toDomain() }
    }
    
    suspend fun getTotalForDate(userId: Long, date: Long): Int {
        return waterIntakeDao.getTotalForDate(userId, date) ?: 0
    }
    
    suspend fun getTotalForDateRange(userId: Long, startDate: Long, endDate: Long): Int {
        return waterIntakeDao.getTotalForDateRange(userId, startDate, endDate) ?: 0
    }
    
    suspend fun getDailyTotalsForWeek(userId: Long, startDate: Long, endDate: Long): List<DailyTotal> {
        return waterIntakeDao.getDailyTotalsForWeek(userId, startDate, endDate)
    }
    
    suspend fun getAverageForDateRange(userId: Long, startDate: Long, endDate: Long): Double {
        return waterIntakeDao.getAverageForDateRange(userId, startDate, endDate) ?: 0.0
    }
    
    suspend fun getActiveDaysCount(userId: Long): Int {
        return waterIntakeDao.getActiveDaysCount(userId)
    }
    
    suspend fun getTotalIntake(userId: Long): Int {
        return waterIntakeDao.getTotalIntake(userId) ?: 0
    }
    
    suspend fun getRecentIntakes(userId: Long, limit: Int = 100): List<WaterIntake> {
        return waterIntakeDao.getRecentIntakes(userId, limit).map { it.toDomain() }
    }
    
    suspend fun getAllIntakes(userId: Long): List<WaterIntake> {
        return waterIntakeDao.getAllIntakes(userId).map { it.toDomain() }
    }
    
    suspend fun deleteIntake(intake: WaterIntake) {
        waterIntakeDao.deleteIntake(intake.toEntity())
    }
    
    suspend fun deleteIntakeById(id: Long) {
        waterIntakeDao.deleteIntakeById(id)
    }
    
    // Helper function to get start of day timestamp
    fun getStartOfDayTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    // Helper function to get start of week timestamp (Monday)
    fun getStartOfWeekTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    // Helper function to get end of week timestamp (Sunday)
    fun getEndOfWeekTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }
}




