package com.example.medicationreminder.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.medicationreminder.data.MedicationHistory
import com.example.medicationreminder.databinding.ItemHistoryBinding

class HistoryAdapter(
    private val onDeleteClick: (MedicationHistory) -> Unit
) : ListAdapter<MedicationHistory, HistoryAdapter.HistoryViewHolder>(DiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HistoryViewHolder(binding, onDeleteClick)
    }
    
    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class HistoryViewHolder(
        private val binding: ItemHistoryBinding,
        private val onDeleteClick: (MedicationHistory) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(history: MedicationHistory) {
            binding.textMedicationName.text = history.medicationName
            binding.textTakenAt.text = history.getFormattedDate()
            binding.textWasDelayed.visibility = if (history.wasDelayed) View.VISIBLE else View.GONE
            
            binding.buttonDelete.setOnClickListener {
                onDeleteClick(history)
            }
        }
    }
    
    class DiffCallback : DiffUtil.ItemCallback<MedicationHistory>() {
        override fun areItemsTheSame(oldItem: MedicationHistory, newItem: MedicationHistory): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: MedicationHistory, newItem: MedicationHistory): Boolean {
            return oldItem == newItem
        }
    }
}


