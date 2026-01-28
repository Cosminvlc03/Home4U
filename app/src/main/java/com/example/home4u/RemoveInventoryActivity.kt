package com.example.home4u

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.home4u.databinding.ActivityRemoveInventoryBinding

class RemoveInventoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRemoveInventoryBinding
    private lateinit var adapter: InventorySelectionAdapter
    private val inventoryWithSelection = mutableListOf<InventorySelectionItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRemoveInventoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        adapter = InventorySelectionAdapter(inventoryWithSelection)
        binding.recyclerViewInventory.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewInventory.adapter = adapter
        InventoryManager.listenToInventory {
            loadInventory()
        }
        binding.btnBackToInventory.setOnClickListener {
            finish()
        }
        binding.btnRemoveConfirm.setOnClickListener {
            performRemoval()
        }
    }
    private fun loadInventory() {
        inventoryWithSelection.clear()
        InventoryManager.inventoryList.forEach { item ->
            inventoryWithSelection.add(InventorySelectionItem(item, false))
        }
        adapter.notifyDataSetChanged()
    }

    private fun performRemoval() {
        val itemsToRemoveIds = inventoryWithSelection
            .filter { it.isSelected }
            .map { it.item.id }
        if (itemsToRemoveIds.isEmpty()) {
            Toast.makeText(this, "Select items to delete.", Toast.LENGTH_SHORT).show()
            return
        }

        itemsToRemoveIds.forEach { id ->
            InventoryManager.removeInventoryItem(id)
        }

        Toast.makeText(this, "${itemsToRemoveIds.size} items deleted.", Toast.LENGTH_SHORT).show()
        finish()
    }
}