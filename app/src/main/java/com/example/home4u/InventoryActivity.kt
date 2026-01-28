package com.example.home4u

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.home4u.databinding.ActivityInventoryBinding

class InventoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInventoryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInventoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InventoryManager.listenToInventory {
            displayInventory()
        }
        binding.btnBackToHome.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
        binding.btnMinus.setOnClickListener {
            val intent = Intent(this, RemoveInventoryActivity::class.java)
            startActivity(intent)
        }
        binding.btnPlus.setOnClickListener {
            val intent = Intent(this, AddInventoryActivity::class.java)
            startActivity(intent)
        }
        binding.btnGroceryList.setOnClickListener {
            Toast.makeText(this, "Grocery List clicked", Toast.LENGTH_SHORT).show()
        }
        binding.btnGroceryList.setOnClickListener {
            val intent = Intent(this, GroceryActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        displayInventory()
    }

    private fun displayInventory() {
        val items = InventoryManager.inventoryList
        if (items.isNotEmpty()) {
            val listText = items.joinToString(separator = "\n\n") { item ->
                "- ${item.name}"
            }
            binding.textInventoryList.text = listText
        } else {
            binding.textInventoryList.text = "Your inventory is empty."
        }
    }
}