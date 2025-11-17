package com.example.bloom.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.SharedPreferences
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bloom.R

class WaterReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        // Check if user notifications are enabled
        val prefs = applicationContext.getSharedPreferences("bloom_prefs", Context.MODE_PRIVATE)
        val notificationsEnabled = prefs.getBoolean("user_notifications_enabled", true)
        
        if (!notificationsEnabled) {
            android.util.Log.d(TAG, "Notifications disabled by user, skipping reminder")
            return Result.success()
        }
        
        // Send notification
        createNotificationChannel()
        sendNotification()
        
        return Result.success()
    }
    
    private fun createNotificationChannel() {
        val channelId = CHANNEL_ID
        val channelName = "Rappels d'hydratation"
        val importance = NotificationManager.IMPORTANCE_DEFAULT
        
        val channel = NotificationChannel(channelId, channelName, importance)
        channel.description = "Notifications pour vous rappeler de boire de l'eau"
        
        val notificationManager = applicationContext.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager
        
        notificationManager.createNotificationChannel(channel)
    }
    
    private fun sendNotification() {
        val message = "Il est temps de boire de l'eau 💧"
        
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_water_drop)
            .setContentTitle("Bloom - Rappel d'hydratation")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        
        val notificationManager = applicationContext.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager
        
        notificationManager.notify(NOTIFICATION_ID, notification)
        
        android.util.Log.d(TAG, "Water reminder notification sent: $message")
    }
    
    companion object {
        const val CHANNEL_ID = "water_reminder_channel"
        const val NOTIFICATION_ID = 1001
        private const val TAG = "WaterReminderWorker"
    }
}

