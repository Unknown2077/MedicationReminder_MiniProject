package com.example.medicationreminder.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.medicationreminder.data.MedicationSchedule
import com.example.medicationreminder.databinding.ItemScheduleBinding

class ScheduleAdapter(
    private val onEditClick: (MedicationSchedule) -> Unit,
    private val onDeleteClick: (MedicationSchedule) -> Unit,
    private val onMarkTakenClick: (MedicationSchedule) -> Unit
) : ListAdapter<MedicationSchedule, ScheduleAdapter.ScheduleViewHolder>(DiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScheduleViewHolder {
        val binding = ItemScheduleBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ScheduleViewHolder(binding, onEditClick, onDeleteClick, onMarkTakenClick)
    }
    
    override fun onBindViewHolder(holder: ScheduleViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class ScheduleViewHolder(
        private val binding: ItemScheduleBinding,
        private val onEditClick: (MedicationSchedule) -> Unit,
        private val onDeleteClick: (MedicationSchedule) -> Unit,
        private val onMarkTakenClick: (MedicationSchedule) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(schedule: MedicationSchedule) {
            binding.textMedicationName.text = schedule.medicationName
            binding.textTime.text = schedule.getFormattedTime()
            binding.textRepeatDays.text = if (schedule.repeatDays == "DAILY") {
                "Setiap Hari"
            } else {
                schedule.repeatDays.split(",").joinToString(", ") { it.trim() }
            }
            
            binding.buttonEdit.setOnClickListener {
                onEditClick(schedule)
            }
            
            binding.buttonDelete.setOnClickListener {
                onDeleteClick(schedule)
            }
            
            binding.buttonMarkTaken.setOnClickListener {
                onMarkTakenClick(schedule)
            }
            
            binding.root.setOnClickListener {
                onEditClick(schedule)
            }
        }
    }
    
    class DiffCallback : DiffUtil.ItemCallback<MedicationSchedule>() {
        override fun areItemsTheSame(oldItem: MedicationSchedule, newItem: MedicationSchedule): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: MedicationSchedule, newItem: MedicationSchedule): Boolean {
            return oldItem == newItem
        }
    }
}


