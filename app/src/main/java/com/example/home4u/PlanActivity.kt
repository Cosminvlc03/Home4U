package com.example.home4u

import android.content.Intent
import android.os.Bundle
import android.provider.CalendarContract
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.home4u.databinding.ActivityPlanBinding
import java.util.Calendar
import java.time.LocalDate

class PlanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPlanBinding
    private var selectedYear: Int = 0
    private var selectedMonth: Int = 0
    private var selectedDay: Int = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val calendar = Calendar.getInstance()
        selectedYear = calendar.get(Calendar.YEAR)
        selectedMonth = calendar.get(Calendar.MONTH)
        selectedDay = calendar.get(Calendar.DAY_OF_MONTH)
        binding.calendarViewPicker.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedYear = year
            selectedMonth = month
            selectedDay = dayOfMonth
        }
        binding.btnBackToActivities.setOnClickListener {
            finish()
        }
        binding.btnAddActivity.setOnClickListener {
            planActivity()
        }
    }
    private fun planActivity() {
        val activityTitle = binding.editTextActivityName.text.toString().trim()
        if (activityTitle.isEmpty()) {
            Toast.makeText(this, "Please enter an activity title.", Toast.LENGTH_SHORT).show()
            return
        }
        val activityDate = LocalDate.of(selectedYear, selectedMonth + 1, selectedDay)
        ActivityManager.addActivity(activityTitle, activityDate)
        Toast.makeText(this, "Activity '$activityTitle' was saved to Firebase.", Toast.LENGTH_LONG).show()
        finish()
    }
}