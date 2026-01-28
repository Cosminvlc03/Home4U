package com.example.home4u

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.home4u.databinding.ActivityActivitiesBinding

class ActivitiesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityActivitiesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityActivitiesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ActivityManager.listenToActivities {
            displayActivities()
        }
        binding.btnBackToHome.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
        binding.btnRemoveActivity.setOnClickListener {
            val intent = Intent(this, RemoveActivity::class.java)
            startActivity(intent)
        }

        binding.btnPlanActivity.setOnClickListener {
            val intent = Intent(this, PlanActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        displayActivities()
    }

    private fun displayActivities() {
        val activities = ActivityManager.activitiesList
        if (activities.isNotEmpty()) {
            val listText = activities.joinToString(separator = "\n\n") { activity ->
                val formattedDate = activity.getLocalDate().toString()
                "${activity.title} \nData: $formattedDate"
            }
            binding.textActivitiesList.text = listText
        } else {
            binding.textActivitiesList.text = "No activities planned."
        }
    }
}