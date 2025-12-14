package com.aquapulse.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aquapulse.app.ui.components.GlassCard
import com.aquapulse.app.ui.components.TransparentButton
import com.aquapulse.app.ui.components.TransparentStatCard
import com.aquapulse.app.ui.theme.GradientUtils
import com.aquapulse.app.ui.theme.TransparencyColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransparencyDemoScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transparency Effects Demo") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TransparencyColors.GlassLight
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF2196F3),
                            Color(0xFF00BCD4),
                            Color(0xFF4CAF50)
                        )
                    )
                )
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Glass-Morphism Cards",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                
                item {
                    GlassCard(
                        backgroundColor = TransparencyColors.GlassLight,
                        borderColor = TransparencyColors.Light30
                    ) {
                        Text(
                            text = "Frosted Glass Card",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "This card has a semi-transparent background with a subtle border, creating a frosted glass effect.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                
                item {
                    Text(
                        text = "Transparent Stat Cards",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TransparentStatCard(
                            title = "Reports",
                            value = "42",
                            icon = Icons.Default.Report,
                            iconTint = Color(0xFF2196F3),
                            modifier = Modifier.weight(1f)
                        )
                        TransparentStatCard(
                            title = "Points",
                            value = "1.2K",
                            icon = Icons.Default.Star,
                            iconTint = Color(0xFFFFC107),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                
                item {
                    Text(
                        text = "Transparent Buttons",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                
                item {
                    TransparentButton(
                        text = "Glass Button",
                        onClick = { },
                        icon = Icons.Default.TouchApp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                item {
                    Text(
                        text = "Opacity Levels",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OpacityDemo("10% Opacity", TransparencyColors.Light10)
                        OpacityDemo("30% Opacity", TransparencyColors.Light30)
                        OpacityDemo("50% Opacity", TransparencyColors.Light50)
                        OpacityDemo("70% Opacity", TransparencyColors.Light70)
                        OpacityDemo("90% Opacity", TransparencyColors.Light90)
                    }
                }
            }
        }
    }
}

@Composable
fun OpacityDemo(label: String, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(color, RoundedCornerShape(12.dp))
            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
    }
}

