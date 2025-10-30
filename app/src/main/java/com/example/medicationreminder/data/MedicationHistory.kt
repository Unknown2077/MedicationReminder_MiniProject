package com.example.medicationreminder.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "medication_history")
data class MedicationHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val scheduleId: Long,
    val medicationName: String,
    val takenAt: Long = System.currentTimeMillis(),
    val wasDelayed: Boolean = false // Whether user postponed from original time
) {
    fun getFormattedDate(): String {
        val date = Date(takenAt)
        val calendar = java.util.Calendar.getInstance().apply {
            time = date
        }
        return String.format(
            "%02d/%02d/%04d %02d:%02d",
            calendar.get(java.util.Calendar.DAY_OF_MONTH),
            calendar.get(java.util.Calendar.MONTH) + 1,
            calendar.get(java.util.Calendar.YEAR),
            calendar.get(java.util.Calendar.HOUR_OF_DAY),
            calendar.get(java.util.Calendar.MINUTE)
        )
    }
}

