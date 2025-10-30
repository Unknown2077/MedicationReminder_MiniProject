package com.example.medicationreminder.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {
    // Schedule operations
    @Query("SELECT * FROM medication_schedules ORDER BY hour, minute")
    fun getAllSchedules(): Flow<List<MedicationSchedule>>
    
    @Query("SELECT * FROM medication_schedules WHERE id = :id")
    suspend fun getScheduleById(id: Long): MedicationSchedule?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: MedicationSchedule): Long
    
    @Update
    suspend fun updateSchedule(schedule: MedicationSchedule)
    
    @Delete
    suspend fun deleteSchedule(schedule: MedicationSchedule)
    
    // History operations
    @Query("SELECT * FROM medication_history ORDER BY takenAt DESC")
    fun getAllHistory(): Flow<List<MedicationHistory>>
    
    @Query("SELECT * FROM medication_history WHERE scheduleId = :scheduleId ORDER BY takenAt DESC")
    fun getHistoryByScheduleId(scheduleId: Long): Flow<List<MedicationHistory>>
    
    @Query("SELECT * FROM medication_history WHERE takenAt >= :startOfDay AND takenAt < :endOfDay ORDER BY takenAt DESC")
    fun getHistoryForDay(startOfDay: Long, endOfDay: Long): Flow<List<MedicationHistory>>
    
    @Insert
    suspend fun insertHistory(history: MedicationHistory)
    
    @Delete
    suspend fun deleteHistory(history: MedicationHistory)
}

