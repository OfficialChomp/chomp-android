package com.example.chomp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chomp.ui.theme.ChompMint
import com.example.chomp.ui.theme.ChompNavy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    xp: Int,
    level: Int,
    streak: Int,
    userName: String,
    onContinueLesson: (String) -> Unit,
    onProfileClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    
    val recommendations = listOf(
        Recommendation("basics", "Knife Skills", "Master the perfect dice", "🔪", Color(0xFFFEF3C7)),
        Recommendation("italian", "Pasta Carbonara", "Traditional style, no cream", "🍝", Color(0xFFFEE2E2)),
        Recommendation("vietnamese", "Fresh Spring Rolls", "Light and healthy snack", "🌯", Color(0xFFD1FAE5))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Welcome back,", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text(if (userName.isNotEmpty()) userName else "Chef", style = MaterialTheme.typography.titleLarge)
                    }
                },
                actions = {
                    IconButton(onClick = onProfileClick) {
                        Surface(modifier = Modifier.size(36.dp), shape = CircleShape, color = Color(0xFF90E4D4)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1F2937), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .background(Color(0xFFF8FAFC))
        ) {
            // Hero Section with Image/Visual
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF1F2937), Color(0xFF334155))))
            ) {
                // Background visual elements
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .offset(x = (-20).dp, y = (-20).dp)
                        .background(Color.White.copy(alpha = 0.05f), CircleShape)
                )
                
                // The Mascot / Hero Content
                Row(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = Color(0xFF90E4D4),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "DAILY GOAL",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1F2937)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Master 5 New\nIngredients Today",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            lineHeight = 28.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { onContinueLesson("basics") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Start Cooking", color = Color(0xFF1F2937), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    
                    // Large Logo Placeholder / Visual
                    Box(
                        modifier = Modifier.size(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ChompLogo(modifier = Modifier.size(90.dp))
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                // High-End Status Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Chef Level $level", color = Color(0xFF1F2937), fontWeight = FontWeight.Black, fontSize = 20.sp)
                                Text("${1000 - (xp % 1000)} XP to level up", color = Color.Gray, fontSize = 12.sp)
                            }
                            Surface(
                                color = Color(0xFFFFF7ED),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("🔥", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("$streak Day Streak", color = Color(0xFFEA580C), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        LinearProgressIndicator(
                            progress = { (xp % 1000) / 1000f },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                            color = Color(0xFF90E4D4),
                            trackColor = Color(0xFFF1F5F9)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Analytics Grid
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DashboardStatCard(Modifier.weight(1f), "12", "Completed", Icons.Default.CheckCircle, Color(0xFF10B981))
                    DashboardStatCard(Modifier.weight(1f), "85%", "Accuracy", Icons.Default.Speed, Color(0xFF3B82F6))
                    DashboardStatCard(Modifier.weight(1f), "4", "New Skills", Icons.Default.AutoAwesome, Color(0xFFF59E0B))
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Personalized Recommendations
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Top Recommendations", style = MaterialTheme.typography.titleMedium, color = Color(0xFF1F2937))
                    Text("View All", style = MaterialTheme.typography.labelLarge, color = Color(0xFF90E4D4))
                }
                Spacer(modifier = Modifier.height(16.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(recommendations) { rec ->
                        RecommendationCard(rec) { onContinueLesson(rec.id) }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardStatCard(modifier: Modifier, value: String, label: String, icon: ImageVector, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.Start) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color(0xFF1F2937))
            Text(label, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        }
    }
}

data class Recommendation(val id: String, val title: String, val subtitle: String, val icon: String, val color: Color)

@Composable
fun RecommendationCard(rec: Recommendation, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(200.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Surface(
                modifier = Modifier.size(56.dp),
                color = rec.color.copy(alpha = 0.2f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(rec.icon, fontSize = 28.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(rec.title, style = MaterialTheme.typography.titleMedium, color = Color(0xFF1F2937))
            Text(rec.subtitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray, maxLines = 1)
        }
    }
}
