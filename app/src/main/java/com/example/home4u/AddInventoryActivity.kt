package com.example.home4u

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.home4u.databinding.ActivityAddInventoryBinding

class AddInventoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddInventoryBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddInventoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnBackToInventory.setOnClickListener {
            finish()
        }
        binding.btnAddConfirm.setOnClickListener {
            performAdd()
        }
    }

    private fun performAdd() {
        val itemName = binding.editTextInventoryName.text.toString().trim()
        if (itemName.isEmpty()) {
            Toast.makeText(this, "Please enter an item name.", Toast.LENGTH_SHORT).show()
            return
        }
        InventoryManager.addInventoryItem(itemName)
        Toast.makeText(this, "Item '$itemName' added.", Toast.LENGTH_SHORT).show()
        finish()
    }
}