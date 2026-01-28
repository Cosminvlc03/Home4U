package com.example.home4u

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.time.LocalDate
import java.time.ZoneId

object ActivityManager {
    private const val TAG = "ActivityManagerRTDB"
    private val db = FirebaseDatabase.getInstance("https://home4u-83b57-default-rtdb.europe-west1.firebasedatabase.app/")
    private val auth = FirebaseAuth.getInstance()
    val activitiesList = mutableListOf<ActivityItem>()
    private fun getActivitiesDatabaseRef(): DatabaseReference {
        val uid = auth.currentUser?.uid ?: "NO_USER"
        return db.getReference("users").child(uid).child("activities")
    }
    fun listenToActivities(onUpdate: () -> Unit) {
        getActivitiesDatabaseRef().addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                activitiesList.clear()
                for (activitySnapshot in snapshot.children) {
                    val activity = activitySnapshot.getValue(ActivityItem::class.java)
                    if (activity != null) {
                        activity.id = activitySnapshot.key ?: ""
                        activitiesList.add(activity)
                    }
                }
                activitiesList.sortBy { it.getLocalDate() }
                onUpdate()
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, "Activity listener failed: ${error.message}", error.toException())
            }
        })
    }

    fun getActivitiesForDate(date: LocalDate): List<ActivityItem> {
        return activitiesList.filter { it.getLocalDate().isEqual(date) }
    }

    fun addActivity(title: String, date: LocalDate) {
        val timestamp = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val newActivity = ActivityItem(
            title = title,
            dateTimestamp = timestamp
        )
        val newActivityRef = getActivitiesDatabaseRef().push()
        newActivity.id = newActivityRef.key ?: ""
        newActivityRef.setValue(newActivity)
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding activity to Firebase Realtime Database", e)
            }
    }

    fun removeActivity(activityId: String) {
        getActivitiesDatabaseRef().child(activityId)
            .removeValue()
            .addOnFailureListener { e ->
                Log.w(TAG, "Error removing activity from Firebase Realtime Database", e)
            }
    }
}