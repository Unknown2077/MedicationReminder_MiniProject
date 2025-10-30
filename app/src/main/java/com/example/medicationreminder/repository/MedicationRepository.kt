package com.example.medicationreminder.repository

import com.example.medicationreminder.data.MedicationDao
import com.example.medicationreminder.data.MedicationHistory
import com.example.medicationreminder.data.MedicationSchedule
import kotlinx.coroutines.flow.Flow

class MedicationRepository(private val dao: MedicationDao) {
    
    fun getAllSchedules(): Flow<List<MedicationSchedule>> = dao.getAllSchedules()
    
    suspend fun getScheduleById(id: Long): MedicationSchedule? = dao.getScheduleById(id)
    
    suspend fun insertSchedule(schedule: MedicationSchedule): Long = dao.insertSchedule(schedule)
    
    suspend fun updateSchedule(schedule: MedicationSchedule) = dao.updateSchedule(schedule)
    
    suspend fun deleteSchedule(schedule: MedicationSchedule) = dao.deleteSchedule(schedule)
    
    fun getAllHistory(): Flow<List<MedicationHistory>> = dao.getAllHistory()
    
    fun getHistoryByScheduleId(scheduleId: Long): Flow<List<MedicationHistory>> = 
        dao.getHistoryByScheduleId(scheduleId)
    
    suspend fun insertHistory(history: MedicationHistory) = dao.insertHistory(history)
    
    suspend fun deleteHistory(history: MedicationHistory) = dao.deleteHistory(history)
}

