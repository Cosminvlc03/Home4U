package com.example.home4u

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

data class GroceryList(
    var id: String = "",
    var name: String = "",
    var items: List<String> = emptyList()
) {
    constructor() : this("", "", emptyList())
}

data class GroceryListSelection(
    val groceryList: GroceryList,
    var isSelected: Boolean
)

object GroceryManager {
    private const val TAG = "GroceryManagerRTDB"
    private val db = FirebaseDatabase.getInstance("https://home4u-83b57-default-rtdb.europe-west1.firebasedatabase.app/")
    private val auth = FirebaseAuth.getInstance()
    val groceryLists = mutableListOf<GroceryList>()
    private fun getGroceryRef(): DatabaseReference {
        val uid = auth.currentUser?.uid ?: "NO_USER"
        return db.getReference("users").child(uid).child("grocery_lists")
    }
    fun listenToGroceryLists(onUpdate: () -> Unit) {
        getGroceryRef().addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                groceryLists.clear()
                for (child in snapshot.children) {
                    val list = child.getValue(GroceryList::class.java)
                    if (list != null) {
                        list.id = child.key ?: ""
                        groceryLists.add(list)
                    }
                }
                onUpdate()
            }
            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, "Grocery listener failed", error.toException())
            }
        })
    }
    fun addGroceryList(name: String, itemsContent: String) {
        val itemsArray = itemsContent.split("\n").filter { it.isNotBlank() }
        val newRef = getGroceryRef().push()
        val newList = GroceryList(
            id = newRef.key ?: "",
            name = name,
            items = itemsArray
        )
        newRef.setValue(newList)
    }
    fun removeGroceryList(listId: String) {
        getGroceryRef().child(listId).removeValue()
    }
    fun updateGroceryList(id: String, newName: String, newItemsRaw: String) {
        val itemsArray = newItemsRaw.split("\n").filter { it.isNotBlank() }
        val listRef = getGroceryRef().child(id)
        val updatedMap = mapOf(
            "name" to newName,
            "items" to itemsArray
        )

        listRef.updateChildren(updatedMap)
    }
}