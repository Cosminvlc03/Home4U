package com.example.home4u

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.home4u.databinding.ActivityRemoveRecipeBinding

class RemoveRecipeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRemoveRecipeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRemoveRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        RecipesManager.listenToRecipes {}
        binding.btnBackToRecipes.setOnClickListener {
            finish()
        }
        binding.btnRemoveConfirm.setOnClickListener {
            performManualRemoval()
        }
    }

    private fun performManualRemoval() {
        val inputName = binding.editTextRecipeNameDelete.text.toString().trim()
        if (inputName.isEmpty()) {
            Toast.makeText(this, "Please enter a name.", Toast.LENGTH_SHORT).show()
            return
        }
        val recipeToDelete = RecipesManager.recipesList.find {
            it.name.equals(inputName, ignoreCase = true)
        }
        if (recipeToDelete != null) {
            RecipesManager.removeRecipe(recipeToDelete.id)
            Toast.makeText(this, "Recipe '${recipeToDelete.name}' deleted.", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Recipe not found.", Toast.LENGTH_SHORT).show()
        }
    }
}