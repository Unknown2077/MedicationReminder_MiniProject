package com.example.medicationreminder.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.medicationreminder.MainActivity
import com.example.medicationreminder.R

object NotificationHelper {
    const val CHANNEL_ID_REMINDER = "medication_reminder_channel"
    const val NOTIFICATION_ID_REMINDER = 1001
    
    const val ACTION_MARK_TAKEN = "com.example.medicationreminder.MARK_TAKEN"
    const val ACTION_POSTPONE = "com.example.medicationreminder.POSTPONE"
    
    const val EXTRA_SCHEDULE_ID = "schedule_id"
    const val EXTRA_MEDICATION_NAME = "medication_name"
    
    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val reminderChannel = NotificationChannel(
                CHANNEL_ID_REMINDER,
                "Medication Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for medication reminders"
                enableVibration(true)
                enableLights(true)
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(reminderChannel)
        }
    }
    
    fun showReminderNotification(
        context: Context,
        scheduleId: Long,
        medicationName: String,
        time: String
    ) {
        // Intent to open MainActivity
        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(EXTRA_SCHEDULE_ID, scheduleId)
        }
        val mainPendingIntent = PendingIntent.getActivity(
            context,
            scheduleId.toInt(),
            mainIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        // Intent for "Sudah Minum" (Mark as Taken)
        val markTakenIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_MARK_TAKEN
            putExtra(EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(EXTRA_MEDICATION_NAME, medicationName)
        }
        val markTakenPendingIntent = PendingIntent.getBroadcast(
            context,
            (scheduleId * 10 + 1).toInt(),
            markTakenIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        // Intent for "Tunda" (Postpone)
        val postponeIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_POSTPONE
            putExtra(EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(EXTRA_MEDICATION_NAME, medicationName)
        }
        val postponePendingIntent = PendingIntent.getBroadcast(
            context,
            (scheduleId * 10 + 2).toInt(),
            postponeIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_REMINDER)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Waktu Minum Obat")
            .setContentText("$medicationName - $time")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Waktunya minum obat: $medicationName\nJam: $time"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(mainPendingIntent)
            .addAction(R.drawable.ic_launcher_foreground, "Sudah Minum", markTakenPendingIntent)
            .addAction(R.drawable.ic_launcher_foreground, "Tunda", postponePendingIntent)
            .setAutoCancel(true)
            .build()
        
        NotificationManagerCompat.from(context).notify(
            (NOTIFICATION_ID_REMINDER + scheduleId.toInt()),
            notification
        )
    }
    
    fun showPostponeNotification(context: Context, medicationName: String) {
        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val mainPendingIntent = PendingIntent.getActivity(
            context,
            0,
            mainIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_REMINDER)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Reminder Ditunda")
            .setContentText("Reminder untuk $medicationName ditunda 15 menit")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Reminder untuk $medicationName telah ditunda selama 15 menit.\nAnda akan mendapat notifikasi lagi setelah waktu tersebut."))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(mainPendingIntent)
            .setAutoCancel(true)
            .build()
        
        NotificationManagerCompat.from(context).notify(
            NOTIFICATION_ID_REMINDER + 9999,
            notification
        )
    }
}


