package com.example.home4u

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.home4u.databinding.ActivityEditGroceryBinding

class EditGroceryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditGroceryBinding
    private var listId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditGroceryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        listId = intent.getStringExtra("EXTRA_LIST_ID")
        val currentList = GroceryManager.groceryLists.find { it.id == listId }

        if (currentList != null) {
            binding.editTextName.setText(currentList.name)
            binding.editTextItems.setText(currentList.items.joinToString("\n"))
        }
        binding.btnSaveChanges.setOnClickListener {
            val newName = binding.editTextName.text.toString().trim()
            val newItemsRaw = binding.editTextItems.text.toString().trim()
            if (newName.isNotEmpty() && newItemsRaw.isNotEmpty() && listId != null) {
                GroceryManager.updateGroceryList(listId!!, newName, newItemsRaw)
                Toast.makeText(this, "List updated!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}