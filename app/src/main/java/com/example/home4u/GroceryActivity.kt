package com.example.home4u

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.home4u.databinding.ActivityGroceryBinding

class GroceryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGroceryBinding
    private lateinit var adapter: GroceryListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroceryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.recyclerViewGrocery.layoutManager = LinearLayoutManager(this)
        GroceryManager.listenToGroceryLists {
            updateList()
        }

        binding.btnBackToInventory.setOnClickListener {
            val intent = Intent(this, InventoryActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        binding.btnRemoveList.setOnClickListener {
            Toast.makeText(this, "Go to Remove Grocery Page", Toast.LENGTH_SHORT).show()
        }

        binding.btnAddList.setOnClickListener {
            val intent = Intent(this, AddGroceryActivity::class.java)
            startActivity(intent)
        }
        binding.btnRemoveList.setOnClickListener {
            val intent = Intent(this, RemoveGroceryActivity::class.java)
            startActivity(intent)
        }
    }

    private fun updateList() {
        adapter = GroceryListAdapter(GroceryManager.groceryLists) { selectedList ->
            val intent = Intent(this, GroceryDetailActivity::class.java)
            intent.putExtra("EXTRA_LIST_ID", selectedList.id)
            startActivity(intent)
        }
        binding.recyclerViewGrocery.adapter = adapter
    }
}