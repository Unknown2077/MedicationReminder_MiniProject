package com.example.medicationreminder

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.medicationreminder.data.MedicationDatabase
import com.example.medicationreminder.utils.NotificationHelper
import kotlinx.coroutines.runBlocking

class MedicationReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {
    
    override fun doWork(): Result {
        val scheduleId = inputData.getLong("scheduleId", -1)
        val medicationName = inputData.getString("medicationName") ?: "Obat"
        
        if (scheduleId == -1L) {
            return Result.failure()
        }
        
        // Get schedule details from database
        runBlocking {
            val database = MedicationDatabase.getDatabase(applicationContext)
            val schedule = database.medicationDao().getScheduleById(scheduleId)
            
            if (schedule != null && schedule.isActive) {
                // Show notification
                NotificationHelper.showReminderNotification(
                    applicationContext,
                    scheduleId,
                    medicationName,
                    schedule.getFormattedTime()
                )
            }
        }
        
        return Result.success()
    }
}

