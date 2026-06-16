package com.example.chomp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.AdsClick
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val earnedBadges = listOf(
        BadgeData("first-cook", "First Cook", "Completed your first recipe", "🍳", "common", "2024-01-15", 100),
        BadgeData("sushi-samurai", "Sushi Samurai", "Mastered Japanese cuisine", "🍣", "rare", "2024-01-20", 500),
        BadgeData("pasta-pro", "Pasta Pro", "Completed 5 Italian dishes", "🍝", "uncommon", "2024-01-18", 250),
        BadgeData("photo-verified", "Photo Verified", "First dish approved by photo verification", "📸", "uncommon", "2024-01-22", 300)
    )

    val availableBadges = listOf(
        BadgeData("spice-master", "Spice Master", "Use 20 different spices", "🌶️", "rare", null, 400, 12, 20),
        BadgeData("veggie-virtuoso", "Veggie Virtuoso", "Complete 10 vegetarian recipes", "🥦", "uncommon", null, 300, 6, 10),
        BadgeData("master-chef", "Master Chef", "Complete 50 recipes with photo verification", "👨‍🍳", "legendary", null, 1000, 8, 50),
        BadgeData("world-traveler", "World Traveler", "Complete recipes from 10 different cuisines", "🌍", "epic", null, 750, 3, 10)
    )

    val milestones = listOf(
        MilestoneData("recipes-10", "Recipe Explorer", "Complete 10 recipes", "📚", 8, 10, "New cuisine unlock", false),
        MilestoneData("xp-5000", "XP Collector", "Earn 5,000 total XP", "💎", 3420, 5000, "Premium avatar frames", false),
        MilestoneData("streak-7", "Weekly Warrior", "Maintain 7-day streak", "🏆", 7, 7, "Streak multiplier boost", true)
    )

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .background(Brush.horizontalGradient(listOf(Color(0xFF90E4D4), Color(0xFF6ED2C1))))
                    .padding(bottom = 16.dp)
            ) {
                TopAppBar(
                    title = { Text("Achievements", color = Color(0xFF1F2937), fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF1F2937))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
                
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AchievementStat(earnedBadges.size.toString(), "Badges")
                    AchievementStat("1150", "XP Earned")
                    AchievementStat("45%", "Comp.")
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = Color(0xFF90E4D4),
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = Color(0xFF90E4D4)
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    selectedContentColor = Color(0xFF1F2937),
                    unselectedContentColor = Color.Gray
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Earned", fontSize = 14.sp)
                    }
                }
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    selectedContentColor = Color(0xFF1F2937),
                    unselectedContentColor = Color.Gray
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdsClick, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Available", fontSize = 14.sp)
                    }
                }
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    selectedContentColor = Color(0xFF1F2937),
                    unselectedContentColor = Color.Gray
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Milestones", fontSize = 14.sp)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().background(Color(0xFFF8FAFC)),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> items(earnedBadges) { badge -> BadgeCard(badge, true) }
                    1 -> items(availableBadges) { badge -> BadgeCard(badge, false) }
                    2 -> items(milestones) { milestone -> MilestoneCard(milestone) }
                }
            }
        }
    }
}

@Composable
fun AchievementStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
        Text(label, fontSize = 12.sp, color = Color(0xFF1F2937).copy(alpha = 0.7f))
    }
}

@Composable
fun BadgeCard(badge: BadgeData, isEarned: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = badge.icon,
                fontSize = 40.sp,
                modifier = Modifier.alpha(if (isEarned) 1f else 0.5f)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(badge.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1F2937))
                    Spacer(modifier = Modifier.width(8.dp))
                    BadgeRarityChip(badge.rarity)
                }
                Text(badge.description, fontSize = 14.sp, color = Color.Gray)
                
                if (!isEarned) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { badge.progress.toFloat() / badge.total },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFF90E4D4),
                        trackColor = Color(0xFFF1F5F9)
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    if (isEarned) {
                        Text("Earned: ${badge.dateEarned}", fontSize = 12.sp, color = Color.Gray)
                    } else {
                        Text("${badge.progress}/${badge.total}", fontSize = 12.sp, color = Color.Gray)
                    }
                    Text("+${badge.xpReward} XP", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6ED2C1))
                }
            }
        }
    }
}

@Composable
fun MilestoneCard(milestone: MilestoneData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = milestone.icon,
                fontSize = 40.sp,
                modifier = Modifier.alpha(if (milestone.completed) 1f else 0.5f)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(milestone.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1F2937))
                    if (milestone.completed) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(color = Color(0xFFD1FAE5), shape = RoundedCornerShape(4.dp)) {
                            Text("Completed", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, color = Color(0xFF065F46))
                        }
                    }
                }
                Text(milestone.description, fontSize = 14.sp, color = Color.Gray)
                if (!milestone.completed) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { milestone.progress.toFloat() / milestone.total },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFF90E4D4),
                        trackColor = Color(0xFFF1F5F9)
                    )
                    Text("${milestone.progress}/${milestone.total}", fontSize = 12.sp, color = Color.Gray)
                }
                Text("Reward: ${milestone.reward}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6ED2C1))
            }
        }
    }
}

@Composable
fun BadgeRarityChip(rarity: String) {
    val (bgColor, textColor) = when (rarity) {
        "common" -> Color(0xFFF1F5F9) to Color(0xFF475569)
        "uncommon" -> Color(0xFFD1FAE5) to Color(0xFF065F46)
        "rare" -> Color(0xFFDBEAFE) to Color(0xFF1E40AF)
        "epic" -> Color(0xFFF3E8FF) to Color(0xFF6B21A8)
        "legendary" -> Color(0xFFFEF3C7) to Color(0xFF92400E)
        else -> Color(0xFFF1F5F9) to Color(0xFF475569)
    }
    Surface(color = bgColor, shape = RoundedCornerShape(6.dp)) {
        Text(rarity, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 10.sp, color = textColor, fontWeight = FontWeight.Bold)
    }
}
