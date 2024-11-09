package com.jzheng.timer.tools

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import com.jzheng.timer.R
import com.jzheng.timer.data.Constants.DAYS_IN_WEEK
import com.jzheng.timer.service.TimerService
import java.util.Calendar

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
            "Timer",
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
            .setContentText("Running in the foreground")
            .setSmallIcon(createIcon(0))
            .setOngoing(true)
            .setSilent(true)
            .setColor(Color.White.toArgb())
            .build()
    }

    fun showNotification(minutes: Int = 0, colorMode: Boolean = false) {
        if (!MyPermissionManager.checkNotificationPermission(context)) {
            MyPermissionManager.requestNotificationPermission(context)
        } else {
            val colorTheme = MyPreferenceManager.getString(
                context,
                context.getString(R.string.selected_color_theme),
                context.getString(R.string.color_theme_AW)
            )

            Log.d("colorTheme", "colorTheme: $colorTheme")

            val icon = if (colorTheme == context.getString(R.string.rainbow)) {
                createRainbowIcon()
            } else {
                createIcon(
                    iconInt = minutes,
                    colorMode = colorMode
                )
            }

            val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(
                    icon
                )
                .setContentTitle("Time Passed")
                .setContentText("Minutes since unlocked: $minutes")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setOngoing(true)
                .setSilent(true)
                .setColor(Color.White.toArgb())
                .build()

            notificationManager.notify(1, notification)
        }


    }

    fun showStaticNotification() {
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.timer)
            .setContentTitle("Timer service")
            .setContentText("Timer service running in the background")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOngoing(true)
            .setSilent(true)
            .setColor(Color.White.toArgb())
            .build()

        notificationManager.notify(1, notification)
    }

    fun showCirclingAnimation(minutes: Int, phases: Int = 8) {
        val handler = Handler(Looper.getMainLooper())
        val iconStates = (0..phases).toList() // Animation stages
        var currentIconState = 0

        val runnable = object : Runnable {
            override fun run() {
                showNotificationMini(minutes, iconStates[currentIconState], phases)
                currentIconState++
                if (currentIconState < iconStates.size) {
                    handler.postDelayed(this, (1000 / phases).toLong()) // Show next stage
                } else {
                    handler.removeCallbacksAndMessages(null) // Stop the animation
                }
            }
        }

        handler.post(runnable) // Start the animation
    }

    fun showBlinkingAnimation(minutes: Int, blinkTimes: Int = 3) {
        val handler = Handler(Looper.getMainLooper())
        var currentIconState = 0
        var blinkCounter = 0

        val runnable = object : Runnable {
            override fun run() {
                showNotificationMini(minutes, currentIconState, 1)
                currentIconState = 1 - currentIconState
                blinkCounter++
                if (blinkCounter < blinkTimes * 2) {
                    handler.postDelayed(this, 200) // Show next stage
                } else {
                    handler.removeCallbacksAndMessages(null) // Stop the animation
                }
            }
        }
        handler.post(runnable) // Start the animation
    }

    private fun showNotificationMini(
        minutes: Int,
        animationStage: Int,
        phases: Int
    ) {


        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(
                createIcon(
                    iconInt = minutes,
                    animationStage = animationStage,
                    totalAnimationStages = phases,
                    colorMode = true
                )
            )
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

    private fun createIcon(
        iconInt: Int,
        animationStage: Int = 8,
        totalAnimationStages: Int = 8,
        colorMode: Boolean = false
    ): IconCompat {
        val colorTheme = MyPreferenceManager.getString(
            context,
            context.getString(R.string.selected_color_theme),
            context.getString(R.string.color_theme_AW)
        )
        val numberIcon = iconInt.coerceAtMost(99)
        val backgroundColor = Color.Transparent
        var textColor = Color.White
        if (colorMode) {
            textColor = when (colorTheme) {
                context.getString(R.string.color_theme_WR) -> {
                    calculateColor(numberIcon, Color.White, Color.Red)
                }

                context.getString(R.string.color_theme_TW) -> {
                    calculateColor(numberIcon, Color.Transparent, Color.White)
                }

                context.getString(R.string.color_theme_TR) -> {
                    calculateColor(numberIcon, Color.Transparent, Color.Red)
                }

                context.getString(R.string.color_theme_WY) -> {
                    calculateColor(numberIcon, Color.White, Color(0xFFFFA500))
                }

                else -> {
                    Color.White
                }
            }
        }

        val size = 192 // Set the size of the icon (in pixels)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val backgroundPaint = Paint().apply {
            isAntiAlias = true
            color = backgroundColor.toArgb()
            style = Paint.Style.FILL
        }

        val framePaint = Paint().apply {
            isAntiAlias = true
            color = textColor.toArgb()
            style = Paint.Style.STROKE // Set to STROKE to draw only the outline
            strokeWidth = size * 0.05f // Adjust the thickness of the circle
        }

        val radius = size * 0.45f
        val circleX = size / 2f
        val circleY = size / 2f

        canvas.drawCircle(circleX, circleY, radius, backgroundPaint)

//        if (animationStage > 0) {
//            val rect = RectF(circleX - radius, circleY - radius, circleX + radius, circleY + radius)
//            val startAngle = -90f
//            val sweepAngle = (animationStage.toFloat() / totalAnimationStages) * 360f
//            canvas.drawArc(rect, startAngle, sweepAngle, false, circlePaint)
//        }

        val path = Path()
        val rect = RectF(size * 0.05f, size * 0.05f, size * 0.95f, size * 0.95f)
        val cornerRadius = size * MyPreferenceManager
            .getInt(context, context.getString(R.string.icon_corner_radius), 60) / 200f
//        path.addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW)

        path.moveTo(rect.centerX(), rect.top)
// Add the right half of the top edge and the right-top corner
        path.arcTo(
            RectF(
                rect.right - cornerRadius * 2,
                rect.top,
                rect.right,
                rect.top + cornerRadius * 2
            ), 270f, 90f
        )
// Add the right edge and bottom-right corner
        path.arcTo(
            RectF(
                rect.right - cornerRadius * 2,
                rect.bottom - cornerRadius * 2,
                rect.right,
                rect.bottom
            ), 0f, 90f
        )
// Add the bottom edge and bottom-left corner
        path.arcTo(
            RectF(
                rect.left,
                rect.bottom - cornerRadius * 2,
                rect.left + cornerRadius * 2,
                rect.bottom
            ), 90f, 90f
        )
// Add the left edge and top-left corner
        path.arcTo(
            RectF(
                rect.left,
                rect.top,
                rect.left + cornerRadius * 2,
                rect.top + cornerRadius * 2
            ), 180f, 90f
        )
// Close the path by adding the left half of the top edge
        path.lineTo(rect.centerX(), rect.top)

        val pathMeasure = PathMeasure(path, false)
        val pathLength = pathMeasure.length

        val partialPathLength = (animationStage.toFloat() / totalAnimationStages) * pathLength

        val partialPath = Path()
        pathMeasure.getSegment(0f, partialPathLength, partialPath, true)

        canvas.drawPath(partialPath, framePaint)

        val textPaint = Paint().apply {
            isAntiAlias = true
            color = textColor.toArgb()
            textSize = if (numberIcon < 10) size * 0.75f else size * 0.65f
            textAlign = Paint.Align.CENTER
            typeface =
                Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD) // Make the text bold
        }
        val textX = size / 2f
        val textY = (size / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)

        canvas.drawText(numberIcon.toString(), textX, textY, textPaint)

        return IconCompat.createWithBitmap(bitmap)
    }

    private fun calculateColor(
        number: Int,
        startColor: Color,
        endColor: Color = Color.Red,
    ): Color {
        val thresholdInMinute =
            MyPreferenceManager.getInt(context, context.getString(R.string.threshold_in_minute), 5)
        val iconColor = if (number < thresholdInMinute) startColor else endColor
        Log.d("iconColor", "iconColor: $iconColor")
        return iconColor
    }

    fun scheduleSurveyNotification() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )
        val dayCount = MyPreferenceManager.getInt(context, "day_count", 1)
        val dayDelay = if (dayCount % DAYS_IN_WEEK == 0) {
            DAYS_IN_WEEK
        } else {
            DAYS_IN_WEEK - 1
        }
        val calendar = Calendar.getInstance().apply {
            //todo change to 6 after testing
            add(Calendar.DAY_OF_YEAR, dayDelay)
            set(Calendar.HOUR_OF_DAY, 21)
            set(Calendar.MINUTE, 0)
        }

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )

        Log.d("survey notification", "")
    }

}


fun isSystemInDarkTheme(context: Context): Boolean {
    return when (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) {
        Configuration.UI_MODE_NIGHT_YES -> true
        Configuration.UI_MODE_NIGHT_NO -> false
        else -> false
    }
}


fun showMessage(context: Context, minutes: Int = 30) {
    Toast.makeText(
        context,
        "Hey, you've used your phone for $minutes minutes!",
        Toast.LENGTH_LONG
    ).show()
}


fun createRainbowIcon(): IconCompat {
    val size = 192
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = size * 0.05f

    // Create rainbow gradient
    val colors = intArrayOf(
        Color.Red.toArgb(),
        Color(0xFFFF7F00).toArgb(), // Orange
        Color.Yellow.toArgb(),
        Color.Green.toArgb(),
        Color(0xFFA6C0FF).toArgb(),
        Color(0xFFC0A6FF).toArgb()  // Violet
    )
    val positions = floatArrayOf(0f, 0.2f, 0.4f, 0.6f, 0.8f, 1f)
    val gradient = LinearGradient(
        0f, 0f, size.toFloat(), size.toFloat(),
        colors, positions, Shader.TileMode.CLAMP
    )
    paint.shader = gradient

    // Draw rounded rectangle
    val rect = RectF(size * 0.05f, size * 0.05f, size * 0.95f, size * 0.95f)
    val cornerRadius = size * 0.3f
    canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint)

    // Draw text
    paint.style = Paint.Style.FILL
    paint.textSize = size * 0.65f
    paint.textAlign = Paint.Align.CENTER
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

    val textX = size / 2f
    val textY = size / 2f - (paint.descent() + paint.ascent()) / 2
    canvas.drawText("99", textX, textY, paint)

    return IconCompat.createWithBitmap(bitmap)
}

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notification = NotificationCompat.Builder(context, "YOUR_CHANNEL_ID")
            .setContentTitle("Please complete your survey.")
            .setSmallIcon(R.drawable.chat)
            .build()

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.notify(2, notification)
    }
}