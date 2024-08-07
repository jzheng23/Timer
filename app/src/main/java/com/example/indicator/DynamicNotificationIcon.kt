package com.example.indicator

import android.util.Log
import androidx.compose.ui.graphics.Color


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

fun calculateColor(
    number: Int,
    startColor: Color,
    endColor: Color = Color.Red,
    upperLimit: Int = 30
): Color {
    // Ensure number is clamped between 0 and 30
    val clampedNumber = number.coerceIn(0, upperLimit)

    // Calculate the interpolation ratio based on the clamped number
    val ratio = clampedNumber / upperLimit.toFloat()

    // Blend the colors based on the interpolation ratio
    return blendColors(startColor, endColor, ratio)
}
fun calculateTextColorGrayRed(number: Int): Color {
    // Ensure number is clamped between 0 and 30
    val clampedNumber = number.coerceIn(0, 30)

    // Calculate the interpolation ratio based on the clamped number
    val ratio = clampedNumber / 30f

    // Define the start and end colors
    val startColor = Color.Gray // White when input = 0
    val endColor = Color.Red // Red when input = 30

    // Blend the colors based on the interpolation ratio
    return blendColors(startColor, endColor, ratio)
}

// Function to blend two colors based on a ratio
fun blendColors(color1: Color, color2: Color, ratio: Float): Color {
    val r = (color1.red * (1 - ratio) + color2.red * ratio).coerceIn(0f, 1f)
    val g = (color1.green * (1 - ratio) + color2.green * ratio).coerceIn(0f, 1f)
    val b = (color1.blue * (1 - ratio) + color2.blue * ratio).coerceIn(0f, 1f)
    val a = (color1.alpha * (1 - ratio) + color2.alpha * ratio).coerceIn(0f, 1f)
    Log.d("color calculation", "r: $r, g: $g, b: $b, a: $a")
    return Color(r, g, b, a)
}

fun getColorForInput(intInput: Int): Color {
    return when (intInput) {
        in 0..15 -> Color.White
        in 16..29 -> blendColors(Color.White,Color.Red,0.5f)
        else -> Color.Red // Covers 30 and above
    }
}
