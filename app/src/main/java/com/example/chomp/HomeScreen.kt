package com.example.chomp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chomp.ui.theme.ChompMint
import com.example.chomp.ui.theme.ChompNavy
import com.example.chomp.ui.theme.ChompSalmon

data class LessonCategory(
    val id: String,
    val title: String,
    val icon: String,
    val color: Color,
    val progress: Float,
    val difficulty: String,
    val skills: List<String>,
    val isFeatured: Boolean = false,
    val isLocked: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    xp: Int,
    level: Int,
    streak: Int,
    completedLessons: Set<String>,
    onLessonSelect: (String) -> Unit,
    onProfileClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }

    val allCategories = listOf(
        LessonCategory("basics", "Cooking Basics", "🍳", Color(0xFFFEF3C7), 0.7f, "Beginner", listOf("Knife Skills", "Heat"), isFeatured = true),
        LessonCategory("vietnamese", "Vietnamese", "🍜", Color(0xFFD1FAE5), 0.0f, "Intermediate", listOf("Broth", "Herbs"), isFeatured = true),
        LessonCategory("italian", "Italian", "🍝", Color(0xFFFEE2E2), 0.2f, "Intermediate", listOf("Pasta", "Sauce"), isFeatured = true),
        LessonCategory("mexican", "Mexican", "🌮", Color(0xFFFFEDD5), 0.0f, "Beginner", listOf("Spices", "Salsa"), isFeatured = true),
        LessonCategory("japanese", "Japanese", "🍣", Color(0xFFF3E8FF), 0.0f, "Advanced", listOf("Umami", "Knives"), isFeatured = true),
        LessonCategory("chinese", "Chinese", "🥡", Color(0xFFFEF9C3), 0.0f, "Intermediate", listOf("Wok", "Steam")),
        LessonCategory("french", "French", "🥐", Color(0xFFE5E7EB), 0.0f, "Advanced", listOf("Sauce", "Pastry")),
        LessonCategory("thai", "Thai", "🥣", Color(0xFFCFFAFE), 0.0f, "Intermediate", listOf("Paste", "Balance")),
        LessonCategory("spanish", "Spanish", "🥘", Color(0xFFFFF1F2), 0.0f, "Intermediate", listOf("Paella", "Tapas")),
        LessonCategory("indian", "Indian", "🍛", Color(0xFFE0E7FF), 0.0f, "Advanced", listOf("Tempering", "Curry")),
        LessonCategory("korean", "Korean", "🥘", Color(0xFFFEE2E2), 0.0f, "Intermediate", listOf("Kimchi", "Grill")),
        LessonCategory("greek", "Greek", "🥗", Color(0xFFDBEAFE), 0.0f, "Beginner", listOf("Olive", "Lemon")),
        LessonCategory("german", "German", "🥨", Color(0xFFF3F4F6), 0.0f, "Intermediate", listOf("Baking", "Roasting")),
        LessonCategory("american", "American", "🍔", Color(0xFFF97316).copy(alpha = 0.1f), 0.0f, "Beginner", listOf("Grill", "Fry")),
        LessonCategory("turkish", "Turkish", "🥙", Color(0xFFFEF3C7), 0.0f, "Intermediate", listOf("Spices", "Grill")),
        LessonCategory("brazilian", "Brazilian", "🥩", Color(0xFFD1FAE5), 0.0f, "Beginner", listOf("Meat", "Fruit"))
    )

    val filteredCategories = allCategories.filter { 
        val matchesSearch = it.title.contains(searchQuery, ignoreCase = true)
        val matchesTab = when (selectedTab) {
            0 -> true // Explore (Show All)
            1 -> it.isFeatured
            2 -> it.id in completedLessons
            else -> true
        }
        matchesSearch && matchesTab
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Chef Level $level", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text("Chomp Kitchen", style = MaterialTheme.typography.headlineMedium)
                    }
                },
                actions = {
                    Surface(
                        color = ChompSalmon.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🔥", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("$streak", style = MaterialTheme.typography.titleSmall, color = ChompSalmon)
                        }
                    }
                    
                    IconButton(onClick = onProfileClick) {
                        Surface(modifier = Modifier.size(32.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 80.dp) // Extra padding for bottom nav
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Overall Progress", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text("${xp % 1000} / 1000 XP", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (xp % 1000) / 1000f },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search 50+ lessons...", style = MaterialTheme.typography.bodyMedium) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        divider = {},
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    ) {
                        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Explore", style = MaterialTheme.typography.bodyMedium) })
                        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Featured", style = MaterialTheme.typography.bodyMedium) })
                        Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Mastered", style = MaterialTheme.typography.bodyMedium) })
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            items(filteredCategories) { category ->
                val isDone = category.id in completedLessons
                LessonItem(category, isCompleted = isDone, onClick = { if (!category.isLocked) onLessonSelect(category.id) })
            }
        }
    }
}

@Composable
fun LessonItem(category: LessonCategory, isCompleted: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clickable(enabled = !category.isLocked) { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (category.isLocked) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (category.isLocked) 0.dp else 4.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.padding(16.dp).fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        color = if (category.isLocked) Color.LightGray else category.color,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(if (category.isLocked) "🔒" else category.icon, fontSize = 20.sp)
                        }
                    }
                    
                    if (isCompleted) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                    } else {
                        Surface(
                            color = when(category.difficulty) {
                                "Beginner" -> Color(0xFFDCFCE7)
                                "Intermediate" -> Color(0xFFFEF9C3)
                                else -> Color(0xFFFEE2E2)
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                category.difficulty,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = ChompNavy
                            )
                        }
                    }
                }

                Column {
                    Text(category.title, style = MaterialTheme.typography.titleMedium, color = ChompNavy)
                    Row(modifier = Modifier.padding(vertical = 6.dp)) {
                        category.skills.take(2).forEach { skill ->
                            Surface(
                                modifier = Modifier.padding(end = 4.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = CircleShape
                            ) {
                                Text(skill, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    
                    if (isCompleted) {
                        Text("Mastered • Replay", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    } else if (!category.isLocked) {
                        Column {
                            LinearProgressIndicator(
                                progress = { category.progress },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${(category.progress * 100).toInt()}% Complete", style = MaterialTheme.typography.labelSmall, color = ChompNavy)
                        }
                    } else {
                        Text("Unlock at Lvl 5", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                }
            }
        }
    }
}
