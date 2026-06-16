package com.example.chomp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
) {
    object Home : BottomNavItem("home", Icons.Default.Home, "Home")
    object Lessons : BottomNavItem("lessons", Icons.Default.Book, "Lessons")
    object Achievements : BottomNavItem("achievements", Icons.Default.EmojiEvents, "Awards")
    object Profile : BottomNavItem("profile", Icons.Default.Person, "Profile")
}

@Composable
fun ChompBottomNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Lessons,
        BottomNavItem.Achievements,
        BottomNavItem.Profile
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isActive = currentRoute == item.route
                
                Column(
                    modifier = Modifier
                        .height(64.dp)
                        .width(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onNavigate(item.route) }
                        .then(
                            if (isActive) {
                                Modifier.background(
                                    Brush.verticalGradient(
                                        // Matching the Mint Brand Identity from the Chomp Logo
                                        colors = listOf(Color(0xFF90E4D4), Color(0xFF6ED2C1))
                                    )
                                )
                            } else Modifier
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        // Use a darker "Chomp Navy" for better contrast on the mint background
                        tint = if (isActive) Color(0xFF1F2937) else Color(0xFF94A3B8),
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (isActive) Color(0xFF1F2937) else Color(0xFF64748B)
                    )
                }
            }
        }
    }
}
