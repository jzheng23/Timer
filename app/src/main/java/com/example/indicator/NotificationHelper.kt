package com.example.indicator

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.util.Log
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat

class NotificationHelper(private val context: Context) {
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val channelId = "default"

    init {
        val channel = NotificationChannel(
            channelId,
            "Default Channel",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            setShowBadge(false)
            setSound(null, null)
            enableVibration(false)
            enableLights(false)
        }
        notificationManager.createNotificationChannel(channel)
    }


    fun showNotification(minutes: Int) {
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(createIcon(minutes))
            .setContentTitle("Time Passed")
            .setContentText("Minutes since unlocked: $minutes")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOngoing(true)
            .setSilent(true)
            .build()

        notificationManager.notify(1, notification)
        Log.d("myNotification","show notification")
    }

    fun clearNotification() {
        notificationManager.cancel(1)
    }
}

fun createIcon(
    iconInt: Int
): IconCompat {
//    val textColor = androidx.compose.ui.graphics.Color.White
    val numberIcon = if (iconInt > 99) 99 else iconInt
    val backgroundColor = androidx.compose.ui.graphics.Color.Transparent
    val textColor = calculateTextColorWhiteRed(numberIcon)

    val size = 192 // Set the size of the icon (in pixels)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // Draw a red background circle
    val backgroundPaint = Paint().apply {
        isAntiAlias = true
        color = backgroundColor.toArgb()
        style = Paint.Style.FILL
    }
    val radius = size / 2f
    val circleX = size / 2f
    val circleY = size / 2f
    canvas.drawCircle(circleX, circleY, radius, backgroundPaint)

    // Draw the number text
//        val numberText = if (number > 99) "99+" else number.toString()
    val textPaint = Paint().apply {
        isAntiAlias = true
        color = textColor.toArgb()
        textSize = (size * 0.9f) // Adjust the text size relative to the icon size
        textAlign = Paint.Align.CENTER
        typeface =
            Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD) // Make the text bold
    }
    val textX = size / 2f
    val textY = (size / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)

    canvas.drawText(numberIcon.toString(), textX, textY, textPaint)

    return IconCompat.createWithBitmap(bitmap)
}