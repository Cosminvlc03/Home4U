package com.example.home4u

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.home4u.databinding.ActivityAddGroceryBinding

class AddGroceryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddGroceryBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddGroceryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnBackToGrocery.setOnClickListener {
            finish()
        }
        binding.btnAddConfirm.setOnClickListener {
            performAddList()
        }
    }

    private fun performAddList() {
        val listName = binding.editTextListName.text.toString().trim()
        val listItemsContent = binding.editTextListItems.text.toString().trim()
        if (listName.isEmpty()) {
            Toast.makeText(this, "Please enter a name for the list.", Toast.LENGTH_SHORT).show()
            return
        }
        if (listItemsContent.isEmpty()) {
            Toast.makeText(this, "Please add some items.", Toast.LENGTH_SHORT).show()
            return
        }
        GroceryManager.addGroceryList(listName, listItemsContent)
        Toast.makeText(this, "List '$listName' added!", Toast.LENGTH_SHORT).show()
        finish()
    }
}