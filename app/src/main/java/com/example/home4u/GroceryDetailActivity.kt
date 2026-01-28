package com.example.home4u

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.home4u.databinding.ActivityGroceryDetailBinding

class GroceryDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGroceryDetailBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroceryDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnBack.setOnClickListener {
            finish()
        }
        val listId = intent.getStringExtra("EXTRA_LIST_ID")
        val selectedList = GroceryManager.groceryLists.find { it.id == listId }
        if (selectedList != null) {
            binding.textDetailName.text = selectedList.name
            binding.recyclerViewDetailItems.layoutManager = LinearLayoutManager(this)
            binding.recyclerViewDetailItems.adapter = GroceryDetailAdapter(selectedList.items)
        } else {
            Toast.makeText(this, "Error: List not found.", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.btnModifyList.setOnClickListener {
            if (selectedList != null) {
                val intent = Intent(this, EditGroceryActivity::class.java)
                intent.putExtra("EXTRA_LIST_ID", selectedList.id)
                startActivity(intent)
                finish()
            }
        }
    }
}