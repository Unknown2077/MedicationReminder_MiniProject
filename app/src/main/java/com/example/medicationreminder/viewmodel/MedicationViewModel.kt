package com.example.medicationreminder.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.example.medicationreminder.MedicationReminderWorker
import com.example.medicationreminder.data.MedicationDatabase
import com.example.medicationreminder.data.MedicationHistory
import com.example.medicationreminder.data.MedicationSchedule
import com.example.medicationreminder.repository.MedicationRepository
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID
import java.util.concurrent.TimeUnit

class MedicationViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: MedicationRepository
    val allSchedules: LiveData<List<MedicationSchedule>>
    val allHistory: LiveData<List<MedicationHistory>>
    
    private val _selectedSchedule = MutableLiveData<MedicationSchedule?>()
    val selectedSchedule: LiveData<MedicationSchedule?> = _selectedSchedule
    
    init {
        val dao = MedicationDatabase.getDatabase(application).medicationDao()
        repository = MedicationRepository(dao)
        allSchedules = repository.getAllSchedules().asLiveData()
        allHistory = repository.getAllHistory().asLiveData()
    }
    
    fun scheduleMedication(schedule: MedicationSchedule) {
        viewModelScope.launch {
            val scheduleId = repository.insertSchedule(schedule)
            val updatedSchedule = schedule.copy(id = scheduleId)
            
            // Schedule WorkManager
            scheduleWorkManager(updatedSchedule)
            
            // Update schedule with work request ID
            repository.updateSchedule(updatedSchedule)
        }
    }
    
    fun updateMedication(schedule: MedicationSchedule) {
        viewModelScope.launch {
            // Cancel existing work if any
            schedule.workRequestId?.let {
                try {
                    WorkManager.getInstance(getApplication()).cancelWorkById(UUID.fromString(it))
                } catch (e: Exception) {
                    // Invalid UUID, ignore
                }
            }
            
            repository.updateSchedule(schedule)
            
            // Reschedule WorkManager
            scheduleWorkManager(schedule)
        }
    }
    
    fun deleteMedication(schedule: MedicationSchedule) {
        viewModelScope.launch {
            // Cancel WorkManager
            schedule.workRequestId?.let {
                try {
                    WorkManager.getInstance(getApplication()).cancelWorkById(UUID.fromString(it))
                } catch (e: Exception) {
                    // Invalid UUID, ignore
                }
            }
            
            repository.deleteSchedule(schedule)
        }
    }
    
    fun markAsTaken(scheduleId: Long, medicationName: String) {
        viewModelScope.launch {
            val history = MedicationHistory(
                scheduleId = scheduleId,
                medicationName = medicationName,
                takenAt = System.currentTimeMillis(),
                wasDelayed = false
            )
            repository.insertHistory(history)
        }
    }
    
    fun deleteHistory(history: MedicationHistory) {
        viewModelScope.launch {
            repository.deleteHistory(history)
        }
    }
    
    private fun scheduleWorkManager(schedule: MedicationSchedule) {
        if (!schedule.isActive) return
        
        val timeInMillis = schedule.getTimeInMillis()
        val delayMillis = timeInMillis - System.currentTimeMillis()
        
        if (delayMillis > 0) {
            val data = Data.Builder()
                .putLong("scheduleId", schedule.id)
                .putString("medicationName", schedule.medicationName)
                .build()
            
            val workRequest = OneTimeWorkRequest.Builder(MedicationReminderWorker::class.java)
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .build()
            
            WorkManager.getInstance(getApplication()).enqueue(workRequest)
            
            // Update schedule with work request ID
            viewModelScope.launch {
                val updatedSchedule = schedule.copy(workRequestId = workRequest.id.toString())
                repository.updateSchedule(updatedSchedule)
            }
        }
    }
    
    fun selectSchedule(schedule: MedicationSchedule?) {
        _selectedSchedule.value = schedule
    }
}

