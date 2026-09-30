package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GoldFoil
import com.example.ui.theme.GoldFoilBright
import com.example.ui.theme.GoldFoilDark

@Composable
fun SacredCrossIcon(
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    tint: Color = GoldFoil
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val beamThickness = w * 0.22f
        val radius = beamThickness / 2f

        val goldBrush = Brush.linearGradient(
            colors = listOf(GoldFoilBright, GoldFoil, GoldFoilDark),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )

        // Vertical beam
        val vertLeft = (w - beamThickness) / 2f
        drawRoundRect(
            brush = goldBrush,
            topLeft = Offset(vertLeft, 0f),
            size = Size(beamThickness, h),
            cornerRadius = CornerRadius(radius, radius)
        )

        // Horizontal beam (placed higher at ~32% from top)
        val horizTop = h * 0.28f
        drawRoundRect(
            brush = goldBrush,
            topLeft = Offset(0f, horizTop),
            size = Size(w, beamThickness),
            cornerRadius = CornerRadius(radius, radius)
        )
    }
}
