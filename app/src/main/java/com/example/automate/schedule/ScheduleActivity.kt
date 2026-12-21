package com.example.automate.schedule

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R
import kotlinx.coroutines.launch

class ScheduleActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var scheduleAdapter: ScheduleAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_schedule)

        recyclerView = findViewById(R.id.rvAllSchedules)
        recyclerView.layoutManager = LinearLayoutManager(this)

        scheduleAdapter = ScheduleAdapter(emptyList())
        recyclerView.adapter = scheduleAdapter

        findViewById<Button>(R.id.backBtn).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        loadSchedules()
    }

    private fun loadSchedules() {
        lifecycleScope.launch {
            try {
                val schedules =
                    ScheduleRepository.getUpcomingSchedules()

                scheduleAdapter = ScheduleAdapter(schedules)
                recyclerView.adapter = scheduleAdapter

                if (schedules.isEmpty()) {
                    Toast.makeText(
                        this@ScheduleActivity,
                        "Belum ada jadwal servis mendatang",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@ScheduleActivity,
                    "Gagal memuat jadwal: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}