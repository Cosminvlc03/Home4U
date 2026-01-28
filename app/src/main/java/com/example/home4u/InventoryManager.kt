package com.example.home4u

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

data class InventoryItem(
    var id: String = "",
    var name: String = ""
) {
    constructor() : this("", "")
}

data class InventorySelectionItem(
    val item: InventoryItem,
    var isSelected: Boolean
)

object InventoryManager {
    private const val TAG = "InventoryManagerRTDB"
    private val db = FirebaseDatabase.getInstance("https://home4u-83b57-default-rtdb.europe-west1.firebasedatabase.app/")
    private val auth = FirebaseAuth.getInstance()
    val inventoryList = mutableListOf<InventoryItem>()
    private fun getInventoryRef(): DatabaseReference {
        val uid = auth.currentUser?.uid ?: "NO_USER"
        return db.getReference("users").child(uid).child("inventory")
    }

    fun listenToInventory(onUpdate: () -> Unit) {
        getInventoryRef().addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                inventoryList.clear()
                for (child in snapshot.children) {
                    val item = child.getValue(InventoryItem::class.java)
                    if (item != null) {
                        item.id = child.key ?: ""
                        inventoryList.add(item)
                    }
                }
                onUpdate()
            }
            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, "Inventory listener failed", error.toException())
            }
        })
    }

    fun addInventoryItem(name: String) {
        val newItemRef = getInventoryRef().push()
        val newItem = InventoryItem(
            id = newItemRef.key ?: "",
            name = name
        )
        newItemRef.setValue(newItem)
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding inventory item", e)
            }
    }

    fun removeInventoryItem(itemId: String) {
        getInventoryRef().child(itemId).removeValue()
    }
}