package com.example.indicator

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat

class NotificationHelper(private val context: Context) {
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val channelId = "default"

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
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

    fun createForegroundNotification(): Notification {
        return NotificationCompat.Builder(context, channelId)
            .setContentTitle("Timer Service")
            .setContentText("Service is running in the foreground")
            .setSmallIcon(createIcon(0))
            .setOngoing(true)
            .setSilent(true)
            .setColor(Color.White.toArgb())
            .build()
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
        Log.d("myNotification", "show notification")
    }

    fun showCirclingAnimation(minutes: Int) {
        val handler = Handler(Looper.getMainLooper())
        val iconStates = (0..8).toList() // Animation stages
        var currentIconState = 0

        val runnable = object : Runnable {
            override fun run() {
                showNotificationMini(minutes, iconStates[currentIconState])
                Log.d("myNotification", "state: $currentIconState")
                currentIconState++

                if (currentIconState < iconStates.size) {
                    handler.postDelayed(this, 50) // Show next stage
                } else {
                    handler.removeCallbacksAndMessages(null) // Stop the animation
                }
            }
        }

        handler.post(runnable) // Start the animation
    }

    fun showBlinkingAnimation(minutes: Int) {
        val handler = Handler(Looper.getMainLooper())
        val iconStates = listOf(0,8) // Animation stages
        var currentIconState = 0
        var blinkCounter = 0

        val runnable = object : Runnable {
            override fun run() {
                showNotificationMini(minutes, iconStates[currentIconState])
                Log.d("myNotification", "state: $currentIconState")
                currentIconState = 1 - currentIconState
                blinkCounter++

                if (blinkCounter < 6) {
                    handler.postDelayed(this, 200) // Show next stage
                } else {
                    handler.removeCallbacksAndMessages(null) // Stop the animation
                }
            }
        }

        handler.post(runnable) // Start the animation
    }

    private fun showNotificationMini(minutes: Int, animationStage: Int) {
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(createIcon(minutes, animationStage))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOngoing(true)
            .setSilent(true)
            .setColor(Color.White.toArgb())
            .build()

        notificationManager.notify(1, notification)
    }

    fun clearNotification() {
        notificationManager.cancel(1)
        context.stopService(Intent(context, TimerService::class.java))
    }
}

fun createIcon(
    iconInt: Int,
    animationStage: Int = 8
): IconCompat {

    val numberIcon = if (iconInt > 99) 99 else iconInt
    val backgroundColor = Color.Transparent
    val textColor = calculateColor(numberIcon, Color.White, Color.White)

    val size = 192 // Set the size of the icon (in pixels)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val backgroundPaint = Paint().apply {
        isAntiAlias = true
        color = backgroundColor.toArgb()
        style = Paint.Style.FILL
    }

    val circlePaint = Paint().apply {
        isAntiAlias = true
        color = textColor.toArgb()
        style = Paint.Style.STROKE // Set to STROKE to draw only the outline
        strokeWidth = size * 0.05f // Adjust the thickness of the circle
    }

    val radius = size * 0.45f
    val circleX = size / 2f
    val circleY = size / 2f

    canvas.drawCircle(circleX, circleY, radius, backgroundPaint)

    if (animationStage > 0) {
        val rect = RectF(circleX - radius, circleY - radius, circleX + radius, circleY + radius)
        val startAngle = -90f
        val sweepAngle = when (animationStage) {
            1 -> 45f
            2 -> 90f
            3 -> 135f
            4 -> 180f
            5 -> 225f
            6 -> 270f
            7 -> 315f
            else -> 360f
        }
        canvas.drawArc(rect, startAngle, sweepAngle, false, circlePaint)
    }

    val textPaint = Paint().apply {
        isAntiAlias = true
        color = textColor.toArgb()
        textSize = if (numberIcon < 10) {
            size * 0.75f // Larger for single digit
        } else {
            size * 0.65f  // Smaller for double digits
        } // Adjust the text size relative to the icon size
        textAlign = Paint.Align.CENTER
        typeface =
            Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD) // Make the text bold
    }
    val textX = size / 2f
    val textY = (size / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)

    canvas.drawText(numberIcon.toString(), textX, textY, textPaint)

    return IconCompat.createWithBitmap(bitmap)
}

fun isSystemInDarkTheme(context: Context): Boolean {
    return when (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) {
        Configuration.UI_MODE_NIGHT_YES -> true
        Configuration.UI_MODE_NIGHT_NO -> false
        else -> false
    }
}

fun calculateColor(
    number: Int,
    startColor: Color,
    endColor: Color = Color.Red,
    upperLimit: Int = 30
): Color {

    if (startColor == endColor) {
        return startColor
    }
    // Ensure number is clamped between 0 and 30
    val clampedNumber = number.coerceIn(0, upperLimit)

    // Calculate the interpolation ratio based on the clamped number
    val ratio = clampedNumber / upperLimit.toFloat()

    // Blend the colors based on the interpolation ratio
    return blendColors(startColor, endColor, ratio)
}

fun blendColors(color1: Color, color2: Color, ratio: Float): Color {
    val r = (color1.red * (1 - ratio) + color2.red * ratio).coerceIn(0f, 1f)
    val g = (color1.green * (1 - ratio) + color2.green * ratio).coerceIn(0f, 1f)
    val b = (color1.blue * (1 - ratio) + color2.blue * ratio).coerceIn(0f, 1f)
    val a = (color1.alpha * (1 - ratio) + color2.alpha * ratio).coerceIn(0f, 1f)
    Log.d("color calculation", "r: $r, g: $g, b: $b, a: $a")
    return Color(r, g, b, a)
}

fun showMessage(context: Context, minutes: Int = 30) {
    Toast.makeText(
        context,
        "Hey, you've used your phone for $minutes minutes!",
        Toast.LENGTH_LONG
    ).show()
}