package com.example.home4u

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.example.home4u.databinding.ActivityEditRecipeBinding
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream

class EditRecipeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditRecipeBinding
    private var selectedImageUri: Uri? = null
    private var tempImageUri: Uri? = null
    private var originalImageString: String = ""
    private var recipeId: String? = null
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            displayImage(uri)
        }
    }
    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { isSuccess ->
        if (isSuccess && tempImageUri != null) {
            selectedImageUri = tempImageUri
            displayImage(tempImageUri!!)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnBack.setOnClickListener { finish() }
        recipeId = intent.getStringExtra("EXTRA_RECIPE_ID")
        val currentRecipe = RecipesManager.recipesList.find { it.id == recipeId }
        if (currentRecipe != null) {
            binding.editTextRecipeName.setText(currentRecipe.name)
            binding.editTextIngredients.setText(currentRecipe.ingredients.joinToString("\n"))
            binding.editTextSteps.setText(currentRecipe.steps.joinToString("\n"))
            originalImageString = currentRecipe.imageUrl
            if (originalImageString.isNotEmpty()) {
                try {
                    val decodedBytes = Base64.decode(originalImageString, Base64.DEFAULT)
                    val decodedBitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                    binding.imagePreview.setImageBitmap(decodedBitmap)
                    binding.imagePreview.setPadding(0, 0, 0, 0)
                    binding.imagePreview.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                } catch (e: Exception) {
                }
            }
        }
        binding.btnChangePhoto.setOnClickListener {
            showImageSourceDialog()
        }
        binding.btnSaveChanges.setOnClickListener {
            saveChanges()
        }
    }

    private fun showImageSourceDialog() {
        val options = arrayOf("Take Photo", "Choose from Gallery")
        AlertDialog.Builder(this)
            .setTitle("Change Image")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openCamera()
                    1 -> openGallery()
                }
            }
            .show()
    }

    private fun openGallery() {
        pickImageLauncher.launch("image/*")
    }

    private fun openCamera() {
        val tempFile = File.createTempFile("recipe_photo_", ".jpg", externalCacheDir)
        tempImageUri = FileProvider.getUriForFile(
            this,
            "${packageName}.provider",
            tempFile
        )
        takePictureLauncher.launch(tempImageUri!!)
    }

    private fun displayImage(uri: Uri) {
        binding.imagePreview.setImageURI(uri)
        binding.imagePreview.setPadding(0, 0, 0, 0)
        binding.imagePreview.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
    }

    private fun saveChanges() {
        val name = binding.editTextRecipeName.text.toString().trim()
        val ingredients = binding.editTextIngredients.text.toString().trim()
        val steps = binding.editTextSteps.text.toString().trim()
        if (name.isEmpty() || ingredients.isEmpty() || steps.isEmpty() || recipeId == null) {
            Toast.makeText(this, "Please fill all text fields.", Toast.LENGTH_SHORT).show()
            return
        }
        val finalImageString = if (selectedImageUri != null) {
            convertUriToBase64(selectedImageUri!!)
        } else {
            originalImageString
        }
        RecipesManager.updateRecipe(recipeId!!, name, ingredients, steps, finalImageString)
        Toast.makeText(this, "Recipe updated!", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun convertUriToBase64(uri: Uri): String {
        try {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            val aspectRatio = originalBitmap.height.toFloat() / originalBitmap.width.toFloat()
            val newWidth = 600
            val newHeight = (newWidth * aspectRatio).toInt()
            val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, newWidth, newHeight, true)
            val byteArrayOutputStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, byteArrayOutputStream)
            val byteArray = byteArrayOutputStream.toByteArray()
            return Base64.encodeToString(byteArray, Base64.DEFAULT)
        } catch (e: Exception) {
            return ""
        }
    }
}