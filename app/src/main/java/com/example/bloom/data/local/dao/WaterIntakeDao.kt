package com.example.bloom.data.local.dao

import androidx.room.*
import com.example.bloom.data.local.entity.WaterIntakeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterIntakeDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIntake(intake: WaterIntakeEntity): Long
    
    @Query("SELECT * FROM water_intakes WHERE userId = :userId AND date = :date")
    fun getIntakesForDate(userId: Long, date: Long): Flow<List<WaterIntakeEntity>>
    
    @Query("SELECT * FROM water_intakes WHERE userId = :userId AND date = :date")
    suspend fun getIntakesForDateSuspend(userId: Long, date: Long): List<WaterIntakeEntity>
    
    @Query("SELECT SUM(amount) as total FROM water_intakes WHERE userId = :userId AND date = :date")
    suspend fun getTotalForDate(userId: Long, date: Long): Int?
    
    @Query("SELECT SUM(amount) as total FROM water_intakes WHERE userId = :userId AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalForDateRange(userId: Long, startDate: Long, endDate: Long): Int?
    
    @Query("""
        SELECT date, SUM(amount) as total 
        FROM water_intakes 
        WHERE userId = :userId AND date BETWEEN :startDate AND :endDate 
        GROUP BY date
        ORDER BY date ASC
    """)
    suspend fun getDailyTotalsForWeek(userId: Long, startDate: Long, endDate: Long): List<DailyTotal>
    
    @Query("SELECT AVG(total) FROM (SELECT date, SUM(amount) as total FROM water_intakes WHERE userId = :userId AND date BETWEEN :startDate AND :endDate GROUP BY date)")
    suspend fun getAverageForDateRange(userId: Long, startDate: Long, endDate: Long): Double?
    
    @Query("SELECT COUNT(DISTINCT date) FROM water_intakes WHERE userId = :userId")
    suspend fun getActiveDaysCount(userId: Long): Int
    
    @Query("SELECT SUM(amount) FROM water_intakes WHERE userId = :userId")
    suspend fun getTotalIntake(userId: Long): Int?
    
    @Query("SELECT * FROM water_intakes WHERE userId = :userId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentIntakes(userId: Long, limit: Int = 100): List<WaterIntakeEntity>
    
    @Query("SELECT * FROM water_intakes WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getAllIntakes(userId: Long): List<WaterIntakeEntity>
    
    @Delete
    suspend fun deleteIntake(intake: WaterIntakeEntity)
    
    @Query("DELETE FROM water_intakes WHERE id = :id")
    suspend fun deleteIntakeById(id: Long)
}

data class DailyTotal(
    val date: Long,
    val total: Int
)




