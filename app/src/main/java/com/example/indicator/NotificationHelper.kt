package com.example.indicator

import android.animation.ArgbEvaluator
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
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
            .setColor(Color.White.toArgb())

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

    val numberIcon = if (iconInt > 99) 99 else iconInt
    val backgroundColor = Color.Transparent
//    val textColor = androidx.compose.ui.graphics.Color.White
    val textColor = calculateColor(numberIcon, Color.Transparent, Color.White)

    val size = 192 // Set the size of the icon (in pixels)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)


    val backgroundPaint = Paint().apply {
        isAntiAlias = true
        color = backgroundColor.toArgb()
        style = Paint.Style.FILL
    }
    val radius = size / 2f
    val circleX = size / 2f
    val circleY = size / 2f
    canvas.drawCircle(circleX, circleY, radius, backgroundPaint)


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

fun createIcon2(iconInt: Int): IconCompat {
    val numberIcon = iconInt.coerceAtMost(99)  // Cap at 99
    val size = 192 // Size of the icon (in pixels)

    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val textPaint = Paint().apply {
        isAntiAlias = true
        textSize = (size * 0.9f) // Adjust text size
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)

//        val startColor = if (isSystemInDarkTheme(context)) Color.WHITE else Color.BLACK
        val startColor = Color.Gray
        val endColor = Color.Red

        // Calculate color using ArgbEvaluator
        val argbEvaluator = ArgbEvaluator()
        val clampedNumber = numberIcon.coerceIn(0, 30)
        color = argbEvaluator.evaluate(
            clampedNumber / 30f, // Ratio
            startColor,      // Start color
            endColor        // End color
        ) as Int

//        color = when {
//            numberIcon < 15 -> startColor
//            numberIcon >= 30 -> endColor
//            else -> {
//                val argbEvaluator = ArgbEvaluator()
//                argbEvaluator.evaluate(
//                    0.5f, // Ratio from 0 to 1 for inputs 15-29
//                    startColor,
//                    endColor
//                ) as Int
//            }
//        }
    }

    val textX = size / 2f
    val textY = (size / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
    canvas.drawText(numberIcon.toString(), textX, textY, textPaint)

    // Create IconCompat from Bitmap
    return IconCompat.createWithBitmap(bitmap)
}

fun isSystemInDarkTheme(context: Context): Boolean {
    return when (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) {
        Configuration.UI_MODE_NIGHT_YES -> true
        Configuration.UI_MODE_NIGHT_NO -> false
        else -> false
    }
}