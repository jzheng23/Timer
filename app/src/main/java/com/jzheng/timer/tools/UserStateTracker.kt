package com.jzheng.timer.tools

import android.content.Context
import com.google.firebase.database.FirebaseDatabase
import com.jzheng.timer.data.HostManager

object UserStateTracker {
    private val database = FirebaseDatabase.getInstance()
    private val stateRef = database.getReference("user_states")

    fun initializeState(userId: String, context: Context) {
        val host = HostManager.getHost(context)
        val userState = mapOf(
            "day_count" to 1,
            "survey1_completed" to false,
            "survey2_completed" to false,
            "survey3_completed" to false,
            "survey4_completed" to false,
            "tutorial_completed" to false
        )
        stateRef.child(userId).child(host).setValue(userState)
    }

    fun saveValue(userId: String, host: String, key: String, value: Any) {
        stateRef.child(userId).child(host).child(key).setValue(value)
    }
}