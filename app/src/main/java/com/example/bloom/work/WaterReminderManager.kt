package com.example.bloom.work

import android.content.Context
import android.content.SharedPreferences
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class WaterReminderManager(private val context: Context) {
    
    private val workManager = WorkManager.getInstance(context)
    private val prefs: SharedPreferences = context.getSharedPreferences("bloom_prefs", Context.MODE_PRIVATE)
    
    companion object {
        private const val TAG = "WaterReminderManager"
        private const val WORK_NAME = "water_reminder_periodic"
        private const val REPEAT_INTERVAL_HOURS = 2L // 2 hours
    }
    
    /**
     * Start periodic water reminders every 2 hours
     * Reminder Algorithm: every X hours:
     *     if user_notifications_enabled:
     *         send_notification("Il est temps de boire de l'eau 💧")
     * repeatInterval = 2h
     */
    fun startReminders() {
        val notificationsEnabled = prefs.getBoolean("user_notifications_enabled", true)
        
        if (!notificationsEnabled) {
            android.util.Log.d(TAG, "Notifications disabled, not starting reminders")
            return
        }
        
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .setRequiresBatteryNotLow(false)
            .setRequiresCharging(false)
            .build()
        
        val workRequest = PeriodicWorkRequestBuilder<WaterReminderWorker>(
            REPEAT_INTERVAL_HOURS, TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .addTag("water_reminder")
            .build()
        
        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
        
        android.util.Log.d(TAG, "Water reminders started - every $REPEAT_INTERVAL_HOURS hours")
    }
    
    /**
     * Stop periodic water reminders
     */
    fun stopReminders() {
        workManager.cancelUniqueWork(WORK_NAME)
        workManager.cancelAllWorkByTag("water_reminder")
        android.util.Log.d(TAG, "Water reminders stopped")
    }
    
    /**
     * Enable or disable user notifications
     */
    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("user_notifications_enabled", enabled).apply()
        
        if (enabled) {
            startReminders()
        } else {
            stopReminders()
        }
        
        android.util.Log.d(TAG, "Notifications enabled: $enabled")
    }
    
    /**
     * Check if notifications are enabled
     */
    fun areNotificationsEnabled(): Boolean {
        return prefs.getBoolean("user_notifications_enabled", true)
    }
}

