package com.example.bloom.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.bloom.R

class HydrationReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {
    
    override fun doWork(): Result {
        val message = inputData.getString(KEY_MESSAGE) ?: "N'oubliez pas de boire de l'eau! 💧"
        
        createNotificationChannel()
        sendNotification(message)
        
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
    
    private fun sendNotification(message: String) {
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
    }
    
    companion object {
        const val KEY_MESSAGE = "message"
        const val CHANNEL_ID = "hydration_reminders"
        const val NOTIFICATION_ID = 1
    }
}





