package com.example.indicator

//import androidx.core.content.ContextCompat
import androidx.compose.ui.graphics.Color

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
//@Composable
//fun numberNotificationIcon(
//    number: Int,
//    backgroundColor: Color = Color.Transparent
//): IconCompat {
//    val textColor = Color.White
//    val context = LocalContext.current
//
//    val iconBitmap = remember(number, textColor, backgroundColor) {
//        val size = 192 // Set the size of the icon (in pixels)
//        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
//        val canvas = Canvas(bitmap)
//
//        // Draw a background circle
//        val backgroundPaint = Paint().apply {
//            isAntiAlias = true
//            color = backgroundColor.toArgb()
//            style = Paint.Style.FILL
//        }
//        val radius = size / 2f
//        val circleX = size / 2f
//        val circleY = size / 2f
//        canvas.drawCircle(circleX, circleY, radius, backgroundPaint)
//
//        // Determine the text to display
//        val numberText = if (number > 99) "99+" else number.toString()
//
//        if (number > 99) {
//            // Draw "99" with larger size?
//            val textSize99 = size * 0.7f
//            val textPaint99 = Paint().apply {
//                isAntiAlias = true
//                color = textColor.toArgb()
//                textSize = textSize99
//                textAlign = Paint.Align.LEFT
//                typeface = Typeface.DEFAULT
//            }
//
//            // Measure the width of "99"
//            val textWidth99 = textPaint99.measureText("99")
//
//            // Draw "+" with smaller size
//            val textSizePlus = size * 0.5f
//            val textPaintPlus = Paint().apply {
//                isAntiAlias = true
//                color = textColor.toArgb()
//                textSize = textSizePlus
//                textAlign = Paint.Align.LEFT
//                typeface = Typeface.DEFAULT
//            }
//
//            // Measure the width of "+"
//            val textWidthPlus = textPaintPlus.measureText("+")
//
//            // Calculate total width and starting x position
//            val totalWidth = textWidth99 + textWidthPlus
//            val startX = (size - totalWidth) / 2f
//
//            // Calculate the y position
//            val textY = (size / 2f) - ((textPaint99.descent() + textPaint99.ascent()) / 2f)
//
//            // Draw "99"
//            canvas.drawText("99", startX, textY, textPaint99)
//
//            // Draw "+"
//            canvas.drawText("+", startX + textWidth99, textY, textPaintPlus)
//        } else {
//
//            val textPaint = Paint().apply {
//                isAntiAlias = true
//                color = textColor.toArgb()
//                textSize = size * 0.9f  // Adjust the text size based on the length of the text
//                textAlign = Paint.Align.CENTER
//                typeface = Typeface.DEFAULT // Use the default typeface without making it bold
//            }
//            val textX = size / 2f
//            val textY = (size / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
//            canvas.drawText(numberText, textX, textY, textPaint)
//        }
//
//        bitmap
//    }
//
//    return remember(iconBitmap) {
//        IconCompat.createWithBitmap(iconBitmap)
//    }
//}


fun calculateTextColorGreenRed(number: Int): Color {
    val hue = (1 - (number.coerceIn(0, 30) / 30f)) * 120 // Calculate hue based on number (0-120)
    return Color.hsv(hue, 1f, 1f) // Create color using HSV model
}



fun calculateTextColorWhiteRed(number: Int): Color {
    // Ensure number is clamped between 0 and 30
    val clampedNumber = number.coerceIn(0, 30)

    // Calculate the interpolation ratio based on the clamped number
    val ratio = clampedNumber / 30f

    // Define the start and end colors
    val startColor = Color.White // White when input = 0
    val endColor = Color.Red // Red when input = 30

    // Blend the colors based on the interpolation ratio
    return blendColors(startColor, endColor, ratio)
}

// Function to blend two colors based on a ratio
fun blendColors(color1: Color, color2: Color, ratio: Float): Color {
    val r = (color1.red * (1 - ratio) + color2.red * ratio).coerceIn(0f, 1f)
    val g = (color1.green * (1 - ratio) + color2.green * ratio).coerceIn(0f, 1f)
    val b = (color1.blue * (1 - ratio) + color2.blue * ratio).coerceIn(0f, 1f)
    return Color(r, g, b)
}