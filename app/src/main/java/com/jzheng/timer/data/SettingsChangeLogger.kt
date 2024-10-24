package com.jzheng.timer.data

import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue

object SettingsChangeLogger {
    private val database = FirebaseDatabase.getInstance()
    private val logsRef = database.getReference("settings_change_logs")

    fun logSettingChange(userId: String, settingName: String, newValue: Any) {
        val changeLog = mapOf(
            "timestamp" to ServerValue.TIMESTAMP,
            "setting" to settingName,
            "newValue" to newValue
        )
        logsRef.child(userId).push().setValue(changeLog)
    }
}