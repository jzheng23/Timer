package com.jzheng.timer.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.ServerValue
import com.google.firebase.database.Transaction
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
    private val eventCounterRef = database.getReference("screen_event_counters")
    private var lastScreenOnTime: Long? = null

    fun saveScreenStateToFirebase(isScreenOn: Boolean, userId: String) {
        val currentTime = System.currentTimeMillis()

        if (isScreenOn) {
            lastScreenOnTime = currentTime
        } else if (lastScreenOnTime != null) {
            val userCounterRef = eventCounterRef.child(userId)

            userCounterRef.runTransaction(object : Transaction.Handler {
                override fun doTransaction(currentData: MutableData): Transaction.Result {
                    // Get current count or initialize to 0 if not exists
                    val count = currentData.getValue(Int::class.java) ?: 0
                    // Increment count
                    currentData.value = count + 1
                    return Transaction.success(currentData)
                }

                override fun onComplete(error: DatabaseError?, committed: Boolean, currentData: DataSnapshot?) {
                    if (error == null && committed && currentData != null) {
                        val count = currentData.getValue(Int::class.java) ?: return

                        val screenEvent = mapOf(
                            "startTime" to lastScreenOnTime!!,
                            "endTime" to currentTime
                        )

                        screenEventsRef.child(userId).child(count.toString()).setValue(screenEvent)
                        lastScreenOnTime = null
                    }
                }
            })
        }
    }
}