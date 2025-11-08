package com.example.androidexample.core.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object HMGradients {
    // Top glow → deep night
    val PurpleNightTop = listOf(
        Color(0xFF7B5CFF), // glow
        Color(0xFF3C2A6E),
        Color(0xFF120A24)  // deep base
    )

    // Darker variant used when header is collapsed
    val PurpleNightCollapsed = listOf(
        Color(0xFF4E39C6),
        Color(0xFF24163F),
        Color(0xFF0B0714)
    )

    // Soft vignette overlay for depth
    fun vertical(fraction: Float): Brush {
        // simple cross-fade between the two lists
        fun lerp(a: Color, b: Color) = Color(
            red   = a.red   + (b.red   - a.red)   * fraction,
            green = a.green + (b.green - a.green) * fraction,
            blue  = a.blue  + (b.blue  - a.blue)  * fraction,
            alpha = a.alpha + (b.alpha - a.alpha) * fraction
        )
        val start = PurpleNightTop
        val end   = PurpleNightCollapsed
        return Brush.verticalGradient(
            listOf(lerp(start[0], end[0]), lerp(start[1], end[1]), lerp(start[2], end[2]))
        )
    }
}