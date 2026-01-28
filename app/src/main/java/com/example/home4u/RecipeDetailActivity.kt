package com.example.home4u

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.home4u.databinding.ActivityRecipeDetailBinding

class RecipeDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRecipeDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecipeDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        val recipeId = intent.getStringExtra("EXTRA_RECIPE_ID")
        val recipe = RecipesManager.recipesList.find { it.id == recipeId }

        if (recipe != null) {
            binding.textDetailName.text = recipe.name
            binding.textDetailIngredients.text = recipe.ingredients.joinToString("\n") { "• $it" }
            binding.textDetailSteps.text = recipe.steps.mapIndexed { index, step ->
                "${index + 1}. $step"
            }.joinToString("\n\n")
            if (recipe.imageUrl.isNotEmpty()) {
                try {
                    val decodedBytes = Base64.decode(recipe.imageUrl, Base64.DEFAULT)
                    val decodedBitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                    binding.imageDetail.setImageBitmap(decodedBitmap)
                    binding.cardDetailImage.visibility = View.VISIBLE
                } catch (e: Exception) {
                    binding.cardDetailImage.visibility = View.GONE
                }
            } else {
                binding.cardDetailImage.visibility = View.GONE
            }
        } else {
            Toast.makeText(this, "Recipe not found.", Toast.LENGTH_SHORT).show()
            finish()
        }
        binding.btnModifyRecipe.setOnClickListener {
            if (recipe != null) {
                val intent = Intent(this, EditRecipeActivity::class.java)
                intent.putExtra("EXTRA_RECIPE_ID", recipe.id)
                startActivity(intent)
                finish()
            }
        }
    }

}