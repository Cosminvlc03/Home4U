package com.example.home4u

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.home4u.databinding.ActivityRecipesBinding

class RecipesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecipesBinding
    private lateinit var adapter: RecipeListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecipesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackToHome.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
        binding.btnAddRecipe.setOnClickListener {
            val intent = Intent(this, AddRecipeActivity::class.java)
            startActivity(intent)
        }
        binding.btnRemoveRecipe.setOnClickListener {
            Toast.makeText(this, "Remove page coming next!", Toast.LENGTH_SHORT).show()
        }
        binding.recyclerViewRecipes.layoutManager = LinearLayoutManager(this)
        RecipesManager.listenToRecipes {
            adapter = RecipeListAdapter(RecipesManager.recipesList) { selectedRecipe ->
                val intent = Intent(this, RecipeDetailActivity::class.java)
                intent.putExtra("EXTRA_RECIPE_ID", selectedRecipe.id)
                startActivity(intent)
            }
            binding.recyclerViewRecipes.adapter = adapter
        }
        binding.btnRemoveRecipe.setOnClickListener {
            val intent = Intent(this, RemoveRecipeActivity::class.java)
            startActivity(intent)
        }
    }
}