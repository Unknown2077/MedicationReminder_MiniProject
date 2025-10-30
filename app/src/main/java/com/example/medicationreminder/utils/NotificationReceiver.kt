package com.example.medicationreminder.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.example.medicationreminder.MedicationReminderWorker
import com.example.medicationreminder.data.MedicationDatabase
import com.example.medicationreminder.data.MedicationHistory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            NotificationHelper.ACTION_MARK_TAKEN -> {
                val scheduleId = intent.getLongExtra(NotificationHelper.EXTRA_SCHEDULE_ID, -1)
                val medicationName = intent.getStringExtra(NotificationHelper.EXTRA_MEDICATION_NAME) ?: ""
                
                if (scheduleId != -1L) {
                    // Record in history
                    CoroutineScope(Dispatchers.IO).launch {
                        val database = MedicationDatabase.getDatabase(context)
                        val history = MedicationHistory(
                            scheduleId = scheduleId,
                            medicationName = medicationName,
                            takenAt = System.currentTimeMillis(),
                            wasDelayed = false
                        )
                        database.medicationDao().insertHistory(history)
                    }
                    
                    // Cancel notification
                    NotificationManagerCompat.from(context).cancel(
                        NotificationHelper.NOTIFICATION_ID_REMINDER + scheduleId.toInt()
                    )
                }
            }
            NotificationHelper.ACTION_POSTPONE -> {
                val scheduleId = intent.getLongExtra(NotificationHelper.EXTRA_SCHEDULE_ID, -1)
                val medicationName = intent.getStringExtra(NotificationHelper.EXTRA_MEDICATION_NAME) ?: ""
                
                if (scheduleId != -1L) {
                    // Show postpone notification
                    NotificationHelper.showPostponeNotification(context, medicationName)
                    
                    // Reschedule for 15 minutes later
                    CoroutineScope(Dispatchers.IO).launch {
                        val database = MedicationDatabase.getDatabase(context)
                        val schedule = database.medicationDao().getScheduleById(scheduleId)
                        
                        if (schedule != null) {
                            val delayMillis = 15 * 60 * 1000L // 15 minutes
                            val data = Data.Builder()
                                .putLong("scheduleId", scheduleId)
                                .putString("medicationName", medicationName)
                                .build()
                            
                            val workRequest = OneTimeWorkRequest.Builder(MedicationReminderWorker::class.java)
                                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                                .setInputData(data)
                                .build()
                            
                            WorkManager.getInstance(context).enqueue(workRequest)
                            
                            // Cancel current notification
                            NotificationManagerCompat.from(context).cancel(
                                NotificationHelper.NOTIFICATION_ID_REMINDER + scheduleId.toInt()
                            )
                        }
                    }
                }
            }
        }
    }
}


