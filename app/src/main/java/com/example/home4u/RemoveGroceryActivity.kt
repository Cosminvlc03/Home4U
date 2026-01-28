package com.example.home4u

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.home4u.databinding.ActivityRemoveGroceryBinding

class RemoveGroceryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRemoveGroceryBinding
    private lateinit var adapter: GrocerySelectionAdapter
    private val listsWithSelection = mutableListOf<GroceryListSelection>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRemoveGroceryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        adapter = GrocerySelectionAdapter(listsWithSelection)
        binding.recyclerViewRemoveGrocery.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewRemoveGrocery.adapter = adapter
        GroceryManager.listenToGroceryLists {
            loadLists()
        }
        binding.btnBackToGrocery.setOnClickListener {
            finish()
        }
        binding.btnRemoveConfirm.setOnClickListener {
            performRemoval()
        }
    }

    private fun loadLists() {
        listsWithSelection.clear()
        GroceryManager.groceryLists.forEach { list ->
            listsWithSelection.add(GroceryListSelection(list, false))
        }
        adapter.notifyDataSetChanged()
    }

    private fun performRemoval() {
        val listsToRemoveIds = listsWithSelection
            .filter { it.isSelected }
            .map { it.groceryList.id }
        if (listsToRemoveIds.isEmpty()) {
            Toast.makeText(this, "Select lists to delete.", Toast.LENGTH_SHORT).show()
            return
        }
        listsToRemoveIds.forEach { id ->
            GroceryManager.removeGroceryList(id)
        }
        Toast.makeText(this, "${listsToRemoveIds.size} lists deleted.", Toast.LENGTH_SHORT).show()
        finish()
    }
}