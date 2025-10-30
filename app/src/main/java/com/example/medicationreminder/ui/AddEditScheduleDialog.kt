package com.example.medicationreminder.ui

import android.app.Dialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.example.medicationreminder.data.MedicationSchedule
import com.example.medicationreminder.databinding.DialogAddEditScheduleBinding
import java.util.Calendar

class AddEditScheduleDialog(
    private val schedule: MedicationSchedule? = null,
    private val onSave: (MedicationSchedule) -> Unit
) : DialogFragment() {
    
    private var _binding: DialogAddEditScheduleBinding? = null
    private val binding get() = _binding!!
    
    private var selectedHour = 8
    private var selectedMinute = 0
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        return dialog
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddEditScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Fill in existing data if editing
        schedule?.let {
            binding.editTextMedicationName.setText(it.medicationName)
            selectedHour = it.hour
            selectedMinute = it.minute
            updateTimeDisplay()
            
            if (it.repeatDays == "DAILY") {
                binding.chipDaily.isChecked = true
            } else {
                val days = it.repeatDays.split(",").map { d -> d.trim() }
                binding.chipMon.isChecked = days.contains("MON")
                binding.chipTue.isChecked = days.contains("TUE")
                binding.chipWed.isChecked = days.contains("WED")
                binding.chipThu.isChecked = days.contains("THU")
                binding.chipFri.isChecked = days.contains("FRI")
                binding.chipSat.isChecked = days.contains("SAT")
                binding.chipSun.isChecked = days.contains("SUN")
            }
        } ?: run {
            // For new schedule, set current time as default
            val calendar = Calendar.getInstance()
            selectedHour = calendar.get(Calendar.HOUR_OF_DAY)
            selectedMinute = calendar.get(Calendar.MINUTE)
            updateTimeDisplay()
        }
        
        // Setup TimePicker button
        binding.buttonTimePicker.setOnClickListener {
            showTimePickerDialog()
        }
        
        // Handle daily chip
        binding.chipDaily.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.chipMon.isChecked = false
                binding.chipTue.isChecked = false
                binding.chipWed.isChecked = false
                binding.chipThu.isChecked = false
                binding.chipFri.isChecked = false
                binding.chipSat.isChecked = false
                binding.chipSun.isChecked = false
            }
        }
        
        // Handle day chips - uncheck daily if any day is selected
        val dayChips = listOf(
            binding.chipMon, binding.chipTue, binding.chipWed,
            binding.chipThu, binding.chipFri, binding.chipSat, binding.chipSun
        )
        dayChips.forEach { chip ->
            chip.setOnCheckedChangeListener { _, _ ->
                if (chip.isChecked) {
                    binding.chipDaily.isChecked = false
                }
            }
        }
        
        binding.buttonSave.setOnClickListener {
            saveSchedule()
        }
        
        binding.buttonCancel.setOnClickListener {
            dismiss()
        }
    }
    
    private fun showTimePickerDialog() {
        val timePickerDialog = TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                selectedHour = hourOfDay
                selectedMinute = minute
                updateTimeDisplay()
            },
            selectedHour,
            selectedMinute,
            true // 24-hour format
        )
        timePickerDialog.show()
    }
    
    private fun updateTimeDisplay() {
        val timeString = String.format("%02d:%02d", selectedHour, selectedMinute)
        binding.buttonTimePicker.text = timeString
        binding.textSelectedTime.text = "Waktu dipilih: $timeString"
    }
    
    private fun saveSchedule() {
        val medicationName = binding.editTextMedicationName.text.toString().trim()
        
        if (medicationName.isEmpty()) {
            Toast.makeText(requireContext(), "Masukkan nama obat", Toast.LENGTH_SHORT).show()
            binding.editTextMedicationName.requestFocus()
            return
        }
        
        val repeatDays = if (binding.chipDaily.isChecked) {
            "DAILY"
        } else {
            val selectedDays = mutableListOf<String>()
            if (binding.chipMon.isChecked) selectedDays.add("MON")
            if (binding.chipTue.isChecked) selectedDays.add("TUE")
            if (binding.chipWed.isChecked) selectedDays.add("WED")
            if (binding.chipThu.isChecked) selectedDays.add("THU")
            if (binding.chipFri.isChecked) selectedDays.add("FRI")
            if (binding.chipSat.isChecked) selectedDays.add("SAT")
            if (binding.chipSun.isChecked) selectedDays.add("SUN")
            
            if (selectedDays.isEmpty()) {
                Toast.makeText(requireContext(), "Pilih minimal satu hari", Toast.LENGTH_SHORT).show()
                return
            }
            
            selectedDays.joinToString(",")
        }
        
        val newSchedule = schedule?.copy(
            medicationName = medicationName,
            hour = selectedHour,
            minute = selectedMinute,
            repeatDays = repeatDays
        ) ?: MedicationSchedule(
            medicationName = medicationName,
            hour = selectedHour,
            minute = selectedMinute,
            repeatDays = repeatDays,
            isActive = true
        )
        
        onSave(newSchedule)
        dismiss()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


