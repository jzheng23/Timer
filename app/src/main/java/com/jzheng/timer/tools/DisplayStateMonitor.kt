package com.jzheng.timer.tools

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.Looper
import android.util.Log

class DisplayStateMonitor(context: Context) {
    private val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

    private val callback = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) {}
        override fun onDisplayRemoved(displayId: Int) {}
        override fun onDisplayChanged(displayId: Int) {
            val state = displayManager.displays[0].state
            Log.d("DisplayState", "State changed to: $state")
        }
    }

    init {
        displayManager.registerDisplayListener(callback, Handler(Looper.getMainLooper()))
    }
}