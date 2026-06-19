package com.example.data

import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.Color

data class ForgedApp(
    val packageName: String,
    val label: String,
    val launchIntent: Intent?,
    val icon: Drawable,
    val dominantColor: Color,
    val secondaryColor: Color
)
