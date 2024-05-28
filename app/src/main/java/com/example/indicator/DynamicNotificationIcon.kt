package com.example.indicator

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.IconCompat

@Composable
fun DynamicNotificationIcon(
    @DrawableRes iconResId: Int,
    iconColor: Color
): IconCompat {
    val context = LocalContext.current
    val iconBitmap = remember(iconResId, iconColor) {
        val drawable = ContextCompat.getDrawable(context, iconResId)
        val bitmap = Bitmap.createBitmap(
            drawable?.intrinsicWidth ?: 0,
            drawable?.intrinsicHeight ?: 0,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        drawable?.setBounds(0, 0, canvas.width, canvas.height)
        drawable?.setTint(iconColor.toArgb())
        drawable?.draw(canvas)
        bitmap
    }
    return remember(iconBitmap) {
        IconCompat.createWithBitmap(iconBitmap)
    }
}
