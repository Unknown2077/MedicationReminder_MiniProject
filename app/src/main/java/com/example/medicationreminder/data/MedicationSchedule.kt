package com.example.medicationreminder.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Calendar

@Entity(tableName = "medication_schedules")
data class MedicationSchedule(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val medicationName: String,
    val hour: Int,
    val minute: Int,
    val repeatDays: String, // Comma-separated: "MON,TUE,WED" or "DAILY" for every day
    val isActive: Boolean = true,
    val workRequestId: String? = null // Store WorkManager request ID for cancellation
) {
    fun getTimeInMillis(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, minute)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        // If time has passed today, set for tomorrow
        if (calendar.timeInMillis < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        
        return calendar.timeInMillis
    }
    
    fun getRepeatDaysList(): List<String> {
        return if (repeatDays == "DAILY") {
            listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
        } else {
            repeatDays.split(",").map { it.trim() }
        }
    }
    
    fun getFormattedTime(): String {
        return String.format("%02d:%02d", hour, minute)
    }
}

