package com.example.home4u

import android.content.Context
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
import com.example.home4u.databinding.ActivityAddRecipeBinding
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream

class AddRecipeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddRecipeBinding
    private var selectedImageUri: Uri? = null
    private var tempImageUri: Uri? = null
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
        binding = ActivityAddRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnBackToRecipes.setOnClickListener { finish() }
        binding.btnSelectPhoto.setOnClickListener {
            showImageSourceDialog()
        }
        binding.btnAddConfirm.setOnClickListener {
            processAndSaveRecipe()
        }
    }

    private fun showImageSourceDialog() {
        val options = arrayOf("Take Photo", "Choose from Gallery")
        AlertDialog.Builder(this)
            .setTitle("Select Image")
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

    private fun processAndSaveRecipe() {
        val name = binding.editTextRecipeName.text.toString().trim()
        val ingredients = binding.editTextIngredients.text.toString().trim()
        val steps = binding.editTextSteps.text.toString().trim()

        if (name.isEmpty() || ingredients.isEmpty() || steps.isEmpty()) {
            Toast.makeText(this, "Please fill all text fields.", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnAddConfirm.isEnabled = false
        binding.btnAddConfirm.text = "SAVING..."

        if (selectedImageUri != null) {
            val imageString = convertUriToBase64(selectedImageUri!!)
            saveRecipeToDatabase(name, ingredients, steps, imageString)
        } else {
            saveRecipeToDatabase(name, ingredients, steps, "")
        }
    }

    private fun saveRecipeToDatabase(name: String, ingredients: String, steps: String, imageString: String) {
        RecipesManager.addRecipe(name, ingredients, steps, imageString)
        Toast.makeText(this, "Recipe added!", Toast.LENGTH_SHORT).show()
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
            e.printStackTrace()
            return ""
        }
    }
}