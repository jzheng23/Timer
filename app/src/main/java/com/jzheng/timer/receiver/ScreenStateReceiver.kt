package com.jzheng.timer.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.jzheng.timer.R
import com.jzheng.timer.service.TimerService
import com.jzheng.timer.tools.MyPreferenceManager


class ScreenStateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        val serviceIntent = Intent(context, TimerService::class.java)
        val userId = MyPreferenceManager.getString(context, "UID", "")
        val uidValid = MyPreferenceManager.getBoolean(context, "UID_valid", false)

        val isScreenOn = when (intent.action) {
            Intent.ACTION_SCREEN_ON -> {
                serviceIntent.putExtra("isScreenOn", true)
                true
            }
            Intent.ACTION_SCREEN_OFF -> {
                serviceIntent.putExtra("isScreenOn", false)
                false
            }
            else -> return
        }

        context.startService(serviceIntent)

        // Save screen state to Firebase
        if (uidValid) {
            ScreenEventTracker.saveScreenStateToFirebase(isScreenOn, userId)
        }

    }

}

object ScreenEventTracker {
    private val database = FirebaseDatabase.getInstance()
    private val screenEventsRef = database.getReference("screen_events")
    private var lastScreenOnTime: Long? = null
    private val eventCountMap = mutableMapOf<String, Int>()

    fun saveScreenStateToFirebase(isScreenOn: Boolean, userId: String) {
        val currentTime = System.currentTimeMillis()

        if (isScreenOn) {
            lastScreenOnTime = currentTime
        } else if (lastScreenOnTime != null) {
            val screenEvent = HashMap<String, Any>()
            screenEvent["startTime"] = lastScreenOnTime!!
            screenEvent["endTime"] = currentTime

            // Get the current count for this user and increment it
            val eventCount = eventCountMap.getOrDefault(userId, 0) + 1
            eventCountMap[userId] = eventCount

            // Use the event count as the key
            screenEventsRef.child(userId).child(eventCount.toString()).setValue(screenEvent)
            lastScreenOnTime = null
        }
    }
}