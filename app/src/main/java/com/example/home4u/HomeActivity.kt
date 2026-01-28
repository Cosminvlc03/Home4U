package com.example.home4u

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.applandeo.materialcalendarview.CalendarDay
import com.applandeo.materialcalendarview.listeners.OnCalendarDayClickListener
import com.example.home4u.databinding.ActivityHomeBinding
import java.util.Calendar

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnActivities.setOnClickListener { startActivity(Intent(this, ActivitiesActivity::class.java)) }
        binding.homeIcon.setOnClickListener { startActivity(Intent(this, AccountActivity::class.java)) }
        binding.btnInventory.setOnClickListener { startActivity(Intent(this, InventoryActivity::class.java)) }
        binding.btnRecipes.setOnClickListener { startActivity(Intent(this, RecipesActivity::class.java)) }
        ActivityManager.listenToActivities {
            binding.calendarView.post {
                updateCalendarDots()
            }
        }
        binding.calendarView.setOnCalendarDayClickListener(object : OnCalendarDayClickListener {
            override fun onClick(calendarDay: CalendarDay) {
                val selectedDate = java.time.LocalDateTime.ofInstant(
                    calendarDay.calendar.toInstant(),
                    java.time.ZoneId.systemDefault()
                ).toLocalDate()
                val activities = ActivityManager.getActivitiesForDate(selectedDate)
                if (activities.isNotEmpty()) {
                    val titles = activities.joinToString("\n") { "- ${it.title}" }
                    Toast.makeText(this@HomeActivity, "Plans:\n$titles", Toast.LENGTH_LONG).show()
                }
            }
        })
    }

    private fun updateCalendarDots() {
        val events = ArrayList<CalendarDay>()
        for (activity in ActivityManager.activitiesList) {
            if (activity.dateTimestamp == 0L) continue
            try {
                val localDate = java.time.Instant.ofEpochMilli(activity.dateTimestamp)
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate()

                val calendar = Calendar.getInstance()
                calendar.set(localDate.year, localDate.monthValue - 1, localDate.dayOfMonth)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val day = CalendarDay(calendar)
                day.imageDrawable = ContextCompat.getDrawable(this, R.drawable.ic_dot)
                events.add(day)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        binding.calendarView.setCalendarDays(events)
    }
}