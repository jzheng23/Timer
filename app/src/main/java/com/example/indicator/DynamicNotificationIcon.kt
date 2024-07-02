package com.example.indicator

//import androidx.core.content.ContextCompat
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.drawable.IconCompat

//
//@Composable
//fun dynamicNotificationIcon(
//    @DrawableRes iconResId: Int,
//    iconColor: Color
//): IconCompat {
//    val context = LocalContext.current
//    val iconBitmap = remember(iconResId, iconColor) {
//        val drawable = ContextCompat.getDrawable(context, iconResId)
//        val bitmap = Bitmap.createBitmap(
//            drawable?.intrinsicWidth ?: 0,
//            drawable?.intrinsicHeight ?: 0,
//            Bitmap.Config.ARGB_8888
//        )
//        val canvas = Canvas(bitmap)
//        drawable?.setBounds(0, 0, canvas.width, canvas.height)
//        drawable?.setTint(iconColor.toArgb())
//        drawable?.draw(canvas)
//        bitmap
//    }
//    return remember(iconBitmap) {
//        IconCompat.createWithBitmap(iconBitmap)
//    }
//}
@Composable
fun numberNotificationIcon(
    number: Int,
    backgroundColor: Color = Color.Transparent
): IconCompat {
    val textColor = Color.White
//    val textColor = calculateTextColor(number)

    val iconBitmap = remember(number, textColor, backgroundColor) {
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
        val numberText = number.toString()
        val textPaint = Paint().apply {
            isAntiAlias = true
            color = textColor.toArgb()
            textSize = (size * 0.9f) // Adjust the text size relative to the icon size
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD) // Make the text bold
        }
        val textX = size / 2f
        val textY = (size / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
        canvas.drawText(numberText, textX, textY, textPaint)

        bitmap
    }

    return remember(iconBitmap) {
        IconCompat.createWithBitmap(iconBitmap)
    }
}

fun calculateTextColor(number: Int): Color {
    val hue = (1 - (number.coerceIn(0, 100) / 100f)) * 120 // Calculate hue based on number (0-120)
    return Color.hsv(hue, 1f, 1f) // Create color using HSV model
}


