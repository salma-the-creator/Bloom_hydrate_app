package com.example.bloom.work

import android.content.Context
import androidx.work.*
import com.example.bloom.data.repository.ReminderRepository
import com.example.bloom.domain.model.Reminder
import java.util.Calendar
import java.util.concurrent.TimeUnit

class ReminderManager(
    private val context: Context,
    private val reminderRepository: ReminderRepository
) {
    
    private val workManager = WorkManager.getInstance(context)
    
    suspend fun scheduleReminder(reminder: Reminder) {
        if (!reminder.isEnabled) {
            cancelReminder(reminder)
            return
        }
        
        val calendar = Calendar.getInstance()
        val now = calendar.timeInMillis
        
        calendar.set(Calendar.HOUR_OF_DAY, reminder.hour)
        calendar.set(Calendar.MINUTE, reminder.minute)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        var triggerTime = calendar.timeInMillis
        
        // Si l'heure est déjà passée aujourd'hui, programmer pour demain
        if (triggerTime <= now) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            triggerTime = calendar.timeInMillis
        }
        
        val delay = triggerTime - now
        
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()
        
        val workRequest = OneTimeWorkRequestBuilder<HydrationReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setConstraints(constraints)
            .setInputData(
                workDataOf(
                    HydrationReminderWorker.KEY_MESSAGE to reminder.message
                )
            )
            .addTag("reminder_${reminder.id}")
            .build()
        
        // Annuler l'ancien rappel s'il existe
        if (reminder.workRequestId != null) {
            workManager.cancelWorkById(java.util.UUID.fromString(reminder.workRequestId))
        }
        
        // Programmer le nouveau rappel
        workManager.enqueue(workRequest)
        
        // Sauvegarder l'ID du WorkRequest
        reminderRepository.updateWorkRequestId(reminder.id, workRequest.id.toString())
        
        // Programmer le rappel récurrent (tous les jours)
        scheduleRecurringReminder(reminder)
    }
    
    private fun scheduleRecurringReminder(reminder: Reminder) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()
        
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, reminder.hour)
        calendar.set(Calendar.MINUTE, reminder.minute)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        val workRequest = PeriodicWorkRequestBuilder<HydrationReminderWorker>(
            24, TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .setInputData(
                workDataOf(
                    HydrationReminderWorker.KEY_MESSAGE to reminder.message
                )
            )
            .addTag("recurring_reminder_${reminder.id}")
            .build()
        
        workManager.enqueueUniquePeriodicWork(
            "recurring_reminder_${reminder.id}",
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
    }
    
    suspend fun cancelReminder(reminder: Reminder) {
        if (reminder.workRequestId != null) {
            workManager.cancelWorkById(java.util.UUID.fromString(reminder.workRequestId))
        }
        workManager.cancelAllWorkByTag("reminder_${reminder.id}")
        workManager.cancelAllWorkByTag("recurring_reminder_${reminder.id}")
        reminderRepository.updateWorkRequestId(reminder.id, null)
    }
    
    suspend fun scheduleAllReminders() {
        reminderRepository.getEnabledReminders().collect { reminders ->
            reminders.forEach { reminder ->
                scheduleReminder(reminder)
            }
        }
    }
}





