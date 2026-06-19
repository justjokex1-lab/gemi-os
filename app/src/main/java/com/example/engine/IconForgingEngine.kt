package com.example.engine

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import com.example.data.ForgedApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object IconForgingEngine {

    suspend fun forgeSystemApps(context: Context): List<ForgedApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val launchIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        
        val resolveInfos: List<ResolveInfo> = pm.queryIntentActivities(launchIntent, 0)
        
        resolveInfos.mapNotNull { info ->
            try {
                val packageName = info.activityInfo.packageName
                val label = info.loadLabel(pm).toString()
                val icon = info.loadIcon(pm)
                val intent = pm.getLaunchIntentForPackage(packageName)
                
                val (dominant, secondary) = extractDynamicPalette(icon)
                
                ForgedApp(
                    packageName = packageName,
                    label = label,
                    launchIntent = intent,
                    icon = icon,
                    dominantColor = dominant,
                    secondaryColor = secondary
                )
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun extractDynamicPalette(drawable: Drawable): Pair<Color, Color> {
        val bitmap = try {
            when (drawable) {
                is BitmapDrawable -> drawable.bitmap
                else -> {
                    val b = Bitmap.createBitmap(
                        drawable.intrinsicWidth.coerceAtLeast(64),
                        drawable.intrinsicHeight.coerceAtLeast(64),
                        Bitmap.Config.ARGB_8888
                    )
                    val canvas = Canvas(b)
                    drawable.setBounds(0, 0, canvas.width, canvas.height)
                    drawable.draw(canvas)
                    b
                }
            }
        } catch (e: Exception) {
            null
        }

        if (bitmap == null) {
            return Pair(Color(0xFF00FFCC), Color(0xFFFF0055))
        }

        val palette = Palette.from(bitmap).generate()
        
        val dominantArgb = palette.getVibrantColor(
            palette.getDominantColor(0xFF00FFCC.toInt())
        )
        val secondaryArgb = palette.getMutedColor(
            palette.getDarkVibrantColor(0xFFFF0055.toInt())
        )

        return Pair(Color(dominantArgb), Color(secondaryArgb))
    }
}
