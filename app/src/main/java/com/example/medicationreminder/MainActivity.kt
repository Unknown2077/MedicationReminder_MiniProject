package com.example.medicationreminder

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.medicationreminder.ui.HistoryFragment
import com.example.medicationreminder.ui.SchedulesFragment
import com.example.medicationreminder.utils.NotificationHelper
import com.example.medicationreminder.viewmodel.MedicationViewModel
import com.google.android.material.tabs.TabLayoutMediator

class MainActivity : AppCompatActivity() {
    
    private lateinit var viewPager: ViewPager2
    private lateinit var tabLayout: com.google.android.material.tabs.TabLayout
    private lateinit var viewPagerAdapter: ViewPagerAdapter
    private val viewModel: MedicationViewModel by viewModels()
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, "Izin notifikasi diberikan", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Izin notifikasi diperlukan untuk reminder", Toast.LENGTH_LONG).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Create notification channels
        NotificationHelper.createNotificationChannels(this)
        
        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        
        // Setup toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        
        // Setup ViewPager2 and TabLayout
        viewPager = findViewById(R.id.viewPager)
        tabLayout = findViewById(R.id.tabLayout)
        
        viewPagerAdapter = ViewPagerAdapter(this)
        viewPagerAdapter.addFragment(SchedulesFragment(), "Jadwal")
        viewPagerAdapter.addFragment(HistoryFragment(), "Histori")
        
        viewPager.adapter = viewPagerAdapter
        
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = viewPagerAdapter.getPageTitle(position)
        }.attach()
        
        // Setup FAB
        findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAdd)
            .setOnClickListener {
                showAddScheduleDialog()
            }
        
        // Handle intent extras (from notification)
        handleIntent(intent)
    }
    
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }
    
    private fun handleIntent(intent: Intent?) {
        val scheduleId = intent?.getLongExtra(NotificationHelper.EXTRA_SCHEDULE_ID, -1)
        if (scheduleId != -1L) {
            // Switch to schedules tab
            viewPager.currentItem = 0
            // Could highlight the schedule here if needed
        }
    }
    
    private fun showAddScheduleDialog() {
        val schedulesFragment = viewPagerAdapter.getItem(0) as? SchedulesFragment
        schedulesFragment?.showAddEditDialog(null)
    }
}
