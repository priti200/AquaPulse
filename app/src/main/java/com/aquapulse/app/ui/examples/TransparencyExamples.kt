package com.aquapulse.app.ui.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aquapulse.app.ui.components.GlassCard
import com.aquapulse.app.ui.components.TransparentButton
import com.aquapulse.app.ui.components.TransparentStatCard
import com.aquapulse.app.ui.theme.GradientUtils
import com.aquapulse.app.ui.theme.TransparencyColors

/**
 * Example 1: Basic Glass Card
 */
@Composable
fun Example1_BasicGlassCard() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF2196F3), Color(0xFF00BCD4))
                )
            )
            .padding(16.dp)
    ) {
        GlassCard {
            Text("This is a glass card with frosted effect")
        }
    }
}

/**
 * Example 2: Transparent Stat Cards
 */
@Composable
fun Example2_TransparentStats() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF4CAF50), Color(0xFF8BC34A))
                )
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TransparentStatCard(
                title = "Likes",
                value = "1.2K",
                icon = Icons.Default.Favorite,
                iconTint = Color(0xFFE91E63),
                modifier = Modifier.weight(1f)
            )
            TransparentStatCard(
                title = "Stars",
                value = "856",
                icon = Icons.Default.Star,
                iconTint = Color(0xFFFFC107),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Example 3: Custom Transparency Levels
 */
@Composable
fun Example3_CustomTransparency() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Blue)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 30% transparent white
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(TransparencyColors.Light30, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Text("30% Transparent", color = Color.Black)
        }
        
        // 50% transparent white
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(TransparencyColors.Light50, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Text("50% Transparent", color = Color.Black)
        }
        
        // 70% transparent white
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(TransparencyColors.Light70, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Text("70% Transparent", color = Color.Black)
        }
    }
}

/**
 * Example 4: Transparent Gradient Background
 */
@Composable
fun Example4_TransparentGradient() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Background image or content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Red)
        )
        
        // Transparent gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GradientUtils.fadeToTransparent)
        )
        
        // Content on top
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text("Content with gradient overlay", color = Color.White)
        }
    }
}

/**
 * Example 5: Glass Button
 */
@Composable
fun Example5_GlassButton() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFF9800), Color(0xFFFFB74D))
                )
            )
            .padding(16.dp)
    ) {
        TransparentButton(
            text = "Glass Button",
            onClick = { /* Handle click */ },
            icon = Icons.Default.Star,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

