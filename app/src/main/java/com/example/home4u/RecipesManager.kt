package com.example.home4u

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

data class Recipe(
    var id: String = "",
    var name: String = "",
    var ingredients: List<String> = emptyList(),
    var steps: List<String> = emptyList(),
    var imageUrl: String = ""
) {
    constructor() : this("", "", emptyList(), emptyList(), "")
}

data class RecipeSelection(
    val recipe: Recipe,
    var isSelected: Boolean
)

object RecipesManager {
    private const val TAG = "RecipesManagerRTDB"
    private val db = FirebaseDatabase.getInstance("https://home4u-83b57-default-rtdb.europe-west1.firebasedatabase.app/")
    private val auth = FirebaseAuth.getInstance()
    val recipesList = mutableListOf<Recipe>()
    private fun getRecipesRef(): DatabaseReference {
        val uid = auth.currentUser?.uid ?: "NO_USER"
        return db.getReference("users").child(uid).child("recipes")
    }

    fun listenToRecipes(onUpdate: () -> Unit) {
        getRecipesRef().addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                recipesList.clear()
                for (child in snapshot.children) {
                    val recipe = child.getValue(Recipe::class.java)
                    if (recipe != null) {
                        recipe.id = child.key ?: ""
                        recipesList.add(recipe)
                    }
                }
                onUpdate()
            }
            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, "Recipes listener failed", error.toException())
            }
        })
    }
    fun addRecipe(name: String, ingredientsRaw: String, stepsRaw: String, imageString: String) {
        val ingredientsArray = ingredientsRaw.split("\n").filter { it.isNotBlank() }
        val stepsArray = stepsRaw.split("\n").filter { it.isNotBlank() }
        val newRef = getRecipesRef().push()
        val newRecipe = Recipe(
            id = newRef.key ?: "",
            name = name,
            ingredients = ingredientsArray,
            steps = stepsArray,
            imageUrl = imageString
        )
        newRef.setValue(newRecipe)
    }

    fun removeRecipe(recipeId: String) {
        getRecipesRef().child(recipeId).removeValue()
    }

    fun updateRecipe(id: String, name: String, ingredientsRaw: String, stepsRaw: String, imageUrl: String) {
        val ingredientsArray = ingredientsRaw.split("\n").filter { it.isNotBlank() }
        val stepsArray = stepsRaw.split("\n").filter { it.isNotBlank() }
        val recipeRef = getRecipesRef().child(id)
        val updatedMap = mapOf(
            "name" to name,
            "ingredients" to ingredientsArray,
            "steps" to stepsArray,
            "imageUrl" to imageUrl
        )
        recipeRef.updateChildren(updatedMap)
    }
}