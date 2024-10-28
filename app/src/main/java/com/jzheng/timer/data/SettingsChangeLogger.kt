package com.jzheng.timer.data

import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue

object SettingsChangeLogger {
    private val database = FirebaseDatabase.getInstance()
    private val logsRef = database.getReference("settings_change_logs")
    private val eventCountMap = mutableMapOf<String, Int>()

    fun logSettingChange(userId: String, settingName: String, newValue: Int) {
        // Get and increment count for this user
        val count = eventCountMap.getOrDefault(userId, 1) + 1
        eventCountMap[userId] = count

        val changeLog = mapOf(
            "timestamp" to ServerValue.TIMESTAMP,
            "setting" to settingName,
            "newValue" to newValue
        )

        logsRef.child(userId).child(count.toString()).setValue(changeLog)
    }
}