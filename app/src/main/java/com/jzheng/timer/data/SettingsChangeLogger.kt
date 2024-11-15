package com.jzheng.timer.data

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.ServerValue
import com.google.firebase.database.Transaction
import com.jzheng.timer.data.Constants.HOST

object SettingsChangeLogger {
    private val database = FirebaseDatabase.getInstance()
    private val logsRef = database.getReference("settings_change_logs")
    private val counterRef = database.getReference("settings_change_counters")

    fun logSettingChange(userId: String, settingName: String, newValue: Int) {
        val userCounterRef = counterRef.child(userId).child(HOST)

        userCounterRef.runTransaction(object : Transaction.Handler {
            override fun doTransaction(currentData: MutableData): Transaction.Result {
                // Get current count or initialize to 0 if not exists
                val count = currentData.getValue(Int::class.java) ?: 0
                // Increment count
                currentData.value = count + 1
                return Transaction.success(currentData)
            }

            override fun onComplete(
                error: DatabaseError?,
                committed: Boolean,
                currentData: DataSnapshot?
            ) {
                if (error == null && committed && currentData != null) {
                    val count = currentData.getValue(Int::class.java) ?: return

                    val changeLog = mapOf(
                        "timestamp" to ServerValue.TIMESTAMP,
                        "setting" to settingName,
                        "newValue" to newValue
                    )

                    logsRef.child(userId).child(HOST).child(count.toString()).setValue(changeLog)
                }
            }
        })
    }
}