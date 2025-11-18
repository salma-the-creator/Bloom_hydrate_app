package com.example.bloom.data.repository

import com.example.bloom.data.local.dao.ReminderDao
import com.example.bloom.data.local.database.BloomDatabase
import com.example.bloom.data.mapper.EntityMapper.toDomain
import com.example.bloom.data.mapper.EntityMapper.toEntity
import com.example.bloom.domain.model.Reminder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReminderRepository(private val database: BloomDatabase) {
    
    private val reminderDao: ReminderDao = database.reminderDao()
    
    fun getAllReminders(): Flow<List<Reminder>> {
        return reminderDao.getAllReminders()
            .map { list -> list.map { it.toDomain() } }
    }
    
    fun getEnabledReminders(): Flow<List<Reminder>> {
        return reminderDao.getEnabledReminders()
            .map { list -> list.map { it.toDomain() } }
    }
    
    suspend fun getReminderById(id: Long): Reminder? {
        return reminderDao.getReminderById(id)?.toDomain()
    }
    
    suspend fun insertReminder(reminder: Reminder): Long {
        return reminderDao.insertReminder(reminder.toEntity())
    }
    
    suspend fun updateReminder(reminder: Reminder) {
        reminderDao.updateReminder(reminder.toEntity())
    }
    
    suspend fun updateReminderEnabled(id: Long, enabled: Boolean) {
        reminderDao.updateReminderEnabled(id, enabled)
    }
    
    suspend fun updateWorkRequestId(id: Long, workRequestId: String?) {
        reminderDao.updateWorkRequestId(id, workRequestId)
    }
    
    suspend fun deleteReminder(reminder: Reminder) {
        reminderDao.deleteReminder(reminder.toEntity())
    }
    
    suspend fun deleteReminderById(id: Long) {
        reminderDao.deleteReminderById(id)
    }
}





