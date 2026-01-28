package com.example.home4u

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.home4u.databinding.ActivityAccountBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AccountActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAccountBinding
    private lateinit var auth: FirebaseAuth
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAccountBinding.inflate(layoutInflater)
        setContentView(binding.root)
        auth = FirebaseAuth.getInstance()
        val user = auth.currentUser
        if (user != null) {
            binding.textAccountEmail.text = user.email
            val creationTimestamp = user.metadata?.creationTimestamp
            if (creationTimestamp != null) {
                val date = Date(creationTimestamp)
                val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                binding.textAccountDate.text = format.format(date)
            }
            val db = FirebaseDatabase.getInstance("https://home4u-83b57-default-rtdb.europe-west1.firebasedatabase.app/")
            val uid = user.uid
            db.getReference("users").child(uid).child("username").get()
                .addOnSuccessListener { snapshot ->
                    val username = snapshot.value as? String
                    binding.textAccountUsername.text = username ?: "Unknown"
                }
                .addOnFailureListener {
                    binding.textAccountUsername.text = "Error loading"
                }

        } else {
            binding.textAccountEmail.text = "Not logged in"
            binding.textAccountUsername.text = "-"
            binding.textAccountDate.text = "-"
        }
        binding.btnLogout.setOnClickListener { performLogout() }
        binding.btnDeleteAccount.setOnClickListener { confirmDeleteAccount() }
        binding.homeIcon.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
        }
    }

    private fun performLogout() {
        auth.signOut()
        Toast.makeText(this, "Logged out!", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, AuthActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun confirmDeleteAccount() {
        AlertDialog.Builder(this)
            .setTitle("Delete Account")
            .setMessage("Are you sure? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ -> deleteAccount() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteAccount() {
        val user = auth.currentUser
        val uid = user?.uid ?: return
        val db = FirebaseDatabase.getInstance("https://home4u-83b57-default-rtdb.europe-west1.firebasedatabase.app/")
        db.getReference("users").child(uid).child("username").get().addOnSuccessListener { snapshot ->
            val username = snapshot.value as? String
            if (username != null) {
                db.getReference("usernames").child(username).removeValue()
            }
            db.getReference("users").child(uid).removeValue()
            user.delete().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Account deleted.", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, AuthActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Failed to delete: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}