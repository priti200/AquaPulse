package com.aquapulse.app.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object GradientUtils {
    // Primary gradient - Blue to Teal
    val primaryGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF2196F3),
            Color(0xFF00BCD4)
        ),
        start = Offset(0f, 0f),
        end = Offset(1000f, 1000f)
    )
    
    // Vertical gradient for backgrounds
    val verticalGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFE3F2FD),
            Color(0xFFFFFFFF)
        )
    )
    
    // Card gradient - subtle
    val cardGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFF5F5F5)
        )
    )
    
    // Severity gradients
    val lowSeverityGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF4CAF50),
            Color(0xFF66BB6A)
        )
    )
    
    val mediumSeverityGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFFFC107),
            Color(0xFFFFD54F)
        )
    )
    
    val highSeverityGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFFF9800),
            Color(0xFFFFB74D)
        )
    )
    
    val criticalSeverityGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFF44336),
            Color(0xFFE57373)
        )
    )

    // Transparent gradients for glass-morphism effects
    val transparentGlassGradient = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.3f),
            Color.White.copy(alpha = 0.1f)
        ),
        start = Offset(0f, 0f),
        end = Offset(1000f, 1000f)
    )

    val transparentGlassGradientDark = Brush.linearGradient(
        colors = listOf(
            Color.Black.copy(alpha = 0.3f),
            Color.Black.copy(alpha = 0.1f)
        ),
        start = Offset(0f, 0f),
        end = Offset(1000f, 1000f)
    )

    // Transparent primary gradient
    val transparentPrimaryGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF2196F3).copy(alpha = 0.7f),
            Color(0xFF00BCD4).copy(alpha = 0.7f)
        ),
        start = Offset(0f, 0f),
        end = Offset(1000f, 1000f)
    )

    // Fade to transparent gradients
    val fadeToTransparent = Brush.verticalGradient(
        colors = listOf(
            Color.Transparent,
            Color.Black.copy(alpha = 0.6f)
        )
    )

    val fadeToTransparentTop = Brush.verticalGradient(
        colors = listOf(
            Color.Black.copy(alpha = 0.6f),
            Color.Transparent
        )
    )
}

