package com.example.medicationreminder.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.medicationreminder.databinding.FragmentSchedulesBinding
import com.example.medicationreminder.viewmodel.MedicationViewModel

class SchedulesFragment : Fragment() {
    
    private var _binding: FragmentSchedulesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MedicationViewModel by activityViewModels()
    private lateinit var scheduleAdapter: ScheduleAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSchedulesBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        scheduleAdapter = ScheduleAdapter(
            onEditClick = { schedule ->
                viewModel.selectSchedule(schedule)
                showAddEditDialog(schedule)
            },
            onDeleteClick = { schedule ->
                viewModel.deleteMedication(schedule)
            },
            onMarkTakenClick = { schedule ->
                viewModel.markAsTaken(schedule.id, schedule.medicationName)
                Toast.makeText(requireContext(), "${schedule.medicationName} ditandai sudah diminum", Toast.LENGTH_SHORT).show()
            }
        )
        
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = scheduleAdapter
        
        viewModel.allSchedules.observe(viewLifecycleOwner) { schedules ->
            scheduleAdapter.submitList(schedules)
        }
    }
    
    fun showAddEditDialog(schedule: com.example.medicationreminder.data.MedicationSchedule?) {
        val dialog = AddEditScheduleDialog(schedule) { schedule ->
            if (schedule.id == 0L) {
                viewModel.scheduleMedication(schedule)
            } else {
                viewModel.updateMedication(schedule)
            }
        }
        dialog.show(childFragmentManager, "AddEditScheduleDialog")
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


