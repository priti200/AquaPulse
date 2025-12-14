package com.aquapulse.app.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Glass-morphism effect modifier
 * Creates a frosted glass appearance with blur and transparency
 */
fun Modifier.glassMorphism(
    backgroundColor: Color = Color.White.copy(alpha = 0.1f),
    borderColor: Color = Color.White.copy(alpha = 0.2f),
    blurRadius: Dp = 10.dp,
    borderWidth: Dp = 1.dp
): Modifier = this
    .blur(blurRadius)
    .drawBehind {
        drawRect(backgroundColor)
        drawRect(
            color = borderColor,
            style = androidx.compose.ui.graphics.drawscope.Stroke(borderWidth.toPx())
        )
    }

/**
 * Semi-transparent overlay modifier
 */
fun Modifier.transparentOverlay(
    color: Color = Color.Black.copy(alpha = 0.3f)
): Modifier = this.drawBehind {
    drawRect(color)
}

/**
 * Frosted glass effect with customizable opacity
 */
fun Modifier.frostedGlass(
    alpha: Float = 0.7f,
    blurRadius: Dp = 12.dp
): Modifier = this
    .blur(blurRadius)
    .drawBehind {
        drawRect(Color.White.copy(alpha = alpha))
    }

/**
 * Transparency colors for different use cases
 */
object TransparencyColors {
    // Light transparency levels
    val Light10 = Color.White.copy(alpha = 0.1f)
    val Light20 = Color.White.copy(alpha = 0.2f)
    val Light30 = Color.White.copy(alpha = 0.3f)
    val Light40 = Color.White.copy(alpha = 0.4f)
    val Light50 = Color.White.copy(alpha = 0.5f)
    val Light60 = Color.White.copy(alpha = 0.6f)
    val Light70 = Color.White.copy(alpha = 0.7f)
    val Light80 = Color.White.copy(alpha = 0.8f)
    val Light90 = Color.White.copy(alpha = 0.9f)
    
    // Dark transparency levels
    val Dark10 = Color.Black.copy(alpha = 0.1f)
    val Dark20 = Color.Black.copy(alpha = 0.2f)
    val Dark30 = Color.Black.copy(alpha = 0.3f)
    val Dark40 = Color.Black.copy(alpha = 0.4f)
    val Dark50 = Color.Black.copy(alpha = 0.5f)
    val Dark60 = Color.Black.copy(alpha = 0.6f)
    val Dark70 = Color.Black.copy(alpha = 0.7f)
    val Dark80 = Color.Black.copy(alpha = 0.8f)
    val Dark90 = Color.Black.copy(alpha = 0.9f)
    
    // Glass-morphism backgrounds
    val GlassLight = Color(0xFFFFFFFF).copy(alpha = 0.15f)
    val GlassDark = Color(0xFF000000).copy(alpha = 0.15f)
    val GlassPrimary = Color(0xFF2196F3).copy(alpha = 0.2f)
    val GlassSecondary = Color(0xFF66BB6A).copy(alpha = 0.2f)
    
    // Overlay colors
    val OverlayLight = Color(0xFFFFFFFF).copy(alpha = 0.25f)
    val OverlayDark = Color(0xFF000000).copy(alpha = 0.4f)
    val OverlayScrim = Color(0xFF000000).copy(alpha = 0.6f)
}

/**
 * Gradient transparency colors
 */
object TransparentGradients {
    val fadeToTransparent = listOf(
        Color.White.copy(alpha = 1f),
        Color.White.copy(alpha = 0f)
    )
    
    val fadeToTransparentDark = listOf(
        Color.Black.copy(alpha = 1f),
        Color.Black.copy(alpha = 0f)
    )
    
    val glassGradient = listOf(
        Color.White.copy(alpha = 0.3f),
        Color.White.copy(alpha = 0.1f)
    )
    
    val glassGradientDark = listOf(
        Color.Black.copy(alpha = 0.3f),
        Color.Black.copy(alpha = 0.1f)
    )
}

