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
        saveScreenStateToFirebase(isScreenOn)
    }

    private fun saveScreenStateToFirebase(isScreenOn: Boolean) {
        val database = FirebaseDatabase.getInstance()
        val screenEventsRef = database.getReference("screen_events")

        val screenEvent = HashMap<String, Any>()
        screenEvent["timestamp"] = ServerValue.TIMESTAMP
        screenEvent["isScreenOn"] = isScreenOn

        screenEventsRef.push().setValue(screenEvent)
    }
}
