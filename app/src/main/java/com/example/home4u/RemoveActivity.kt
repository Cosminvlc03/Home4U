package com.example.home4u

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.home4u.databinding.ActivityRemoveBinding

class RemoveActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRemoveBinding
    private lateinit var adapter: ActivitySelectionAdapter
    private val activitiesWithSelection = mutableListOf<ActivitySelectionItem>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRemoveBinding.inflate(layoutInflater)
        setContentView(binding.root)
        loadActivities()
        adapter = ActivitySelectionAdapter(activitiesWithSelection)
        binding.recyclerViewActivities.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewActivities.adapter = adapter
        binding.btnBackToActivities.setOnClickListener {
            finish()
        }
        binding.btnRemoveConfirm.setOnClickListener {
            performRemoval()
        }
    }

    private fun loadActivities() {
        activitiesWithSelection.clear()
        ActivityManager.activitiesList.forEach {
            activitiesWithSelection.add(ActivitySelectionItem(it, false))
        }
    }

    private fun performRemoval() {
        val activitiesToRemoveIds = activitiesWithSelection
            .filter { it.isSelected }
            .map { it.activity.id }
        if (activitiesToRemoveIds.isEmpty()) {
            Toast.makeText(this, "Select activities to delete\n.", Toast.LENGTH_SHORT).show()
            return
        }
        activitiesToRemoveIds.forEach { id ->
            ActivityManager.removeActivity(id)
        }
        Toast.makeText(this, "${activitiesToRemoveIds.size} activities deleted.", Toast.LENGTH_SHORT).show()
        finish()
    }
}