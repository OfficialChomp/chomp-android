package com.example.chomp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chomp.ui.theme.ChompNavy

data class LessonModule(
    val id: String,
    val title: String,
    val duration: String,
    val type: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lessonName: String,
    completedGames: Set<String>,
    onStartGame: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    // Definitive Module Registry based on lesson type
    val modules = when(lessonName) {
        "vietnamese" -> listOf(
            LessonModule("theory", "Herbs & Aromatics", "5 min", "theory"),
            LessonModule("ingredients", "Pho Ingredient Sort", "3 min", "game"),
            LessonModule("steps", "Broth Timing", "10 min", "game"),
            LessonModule("cooking-irl", "Cook your Pho", "20 min", "irl")
        )
        "italian" -> listOf(
            LessonModule("theory", "Al Dente Mastery", "5 min", "theory"),
            LessonModule("ingredients", "Pasta Selection", "3 min", "game"),
            LessonModule("steps", "Sauce Emulsion", "10 min", "game"),
            LessonModule("cooking-irl", "Final Carbonara", "20 min", "irl")
        )
        else -> listOf(
            LessonModule("theory", "Knife Safety Basics", "5 min", "theory"),
            LessonModule("ingredients", "Ingredient Catch", "3 min", "game"),
            LessonModule("steps", "The Perfect Dice", "10 min", "game"),
            LessonModule("cooking-irl", "Final Dish IRL", "20 min", "irl")
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(lessonName.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
        ) {
            // Hero Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Brush.verticalGradient(listOf(Color(0xFF90E4D4), Color(0xFF6ED2C1))))
                    .padding(24.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Column {
                    Text("CURRICULUM", style = MaterialTheme.typography.labelLarge, color = ChompNavy.copy(alpha = 0.6f))
                    Text(if (lessonName == "basics") "Mastering the Essentials" else "${lessonName.uppercase()} MASTERY", style = MaterialTheme.typography.headlineLarge, color = ChompNavy)
                    Text("${modules.size} Modules • New: 150 XP • Replay: 30 XP", style = MaterialTheme.typography.bodySmall, color = ChompNavy.copy(alpha = 0.8f))
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Course Content", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 8.dp))
                }
                
                items(modules) { module ->
                    val isDone = module.id in completedGames
                    ModuleItem(module, isDone) {
                        onStartGame(module.id)
                    }
                }
            }
        }
    }
}

@Composable
fun ModuleItem(module: LessonModule, isCompleted: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val icon = when (module.type) {
                "theory" -> Icons.Default.MenuBook
                "game" -> Icons.Default.Gamepad
                "irl" -> Icons.Default.OutdoorGrill
                else -> Icons.Default.PlayArrow
            }

            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = if (isCompleted) Color(0xFFD1FAE5) else Color(0xFFF1F5F9)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon, 
                        contentDescription = null, 
                        tint = if (isCompleted) Color(0xFF10B981) else Color(0xFF94A3B8),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    module.title, 
                    style = MaterialTheme.typography.titleMedium,
                    color = ChompNavy
                )
                Text(
                    if (isCompleted) "Mastered • Earn 30 XP" else "${module.duration} • Earn 150 XP", 
                    style = MaterialTheme.typography.labelSmall, 
                    color = if (isCompleted) Color(0xFF10B981) else Color.Gray
                )
            }

            if (isCompleted) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(24.dp))
            } else {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.LightGray)
            }
        }
    }
}
