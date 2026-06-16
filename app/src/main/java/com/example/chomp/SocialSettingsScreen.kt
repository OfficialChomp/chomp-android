package com.example.chomp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Friend(val id: String, val name: String, val level: Int, val isOnline: Boolean, val status: String = "Friend")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialSettingsScreen(
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    currentLanguage: String,
    onLanguageChange: (String) -> Unit,
    onEditProfile: () -> Unit,
    onBack: () -> Unit,
    isHighContrast: Boolean = false,
    onHighContrastChange: (Boolean) -> Unit = {},
    isColorBlindMode: Boolean = false,
    onColorBlindModeChange: (Boolean) -> Unit = {},
    isLargeText: Boolean = false,
    onLargeTextChange: (Boolean) -> Unit = {}
) {
    var selectedView by remember { mutableStateOf("Social") }
    var showLanguageDialog by remember { mutableStateOf(false) }

    val friends = listOf(
        Friend("1", "Gordon R.", 42, true),
        Friend("2", "Jamie O.", 35, false),
        Friend("3", "Nigella L.", 28, true),
        Friend("4", "Bobby F.", 15, false, "Pending")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(selectedView, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedView == "Social",
                    onClick = { selectedView = "Social" },
                    icon = { Icon(Icons.Default.People, contentDescription = null) },
                    label = { Text("Social") }
                )
                NavigationBarItem(
                    selected = selectedView == "Settings",
                    onClick = { selectedView = "Settings" },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Settings") }
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (selectedView == "Social") {
                SocialView(friends)
            } else {
                SettingsView(
                    currentLanguage = currentLanguage,
                    isDarkMode = isDarkMode,
                    onDarkModeChange = onDarkModeChange,
                    onLanguageClick = { showLanguageDialog = true },
                    onEditProfile = onEditProfile,
                    isHighContrast = isHighContrast,
                    onHighContrastChange = onHighContrastChange,
                    isColorBlindMode = isColorBlindMode,
                    onColorBlindModeChange = onColorBlindModeChange,
                    isLargeText = isLargeText,
                    onLargeTextChange = onLargeTextChange
                )
            }
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Select Language") },
            text = {
                Column {
                    listOf("English", "Spanish", "Vietnamese", "Italian", "Japanese", "French").forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLanguageChange(lang)
                                    showLanguageDialog = false
                                }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = currentLanguage == lang, onClick = null)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(lang)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
fun SocialView(friends: List<Friend>) {
    var searchQuery by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search or add friends...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { /* Add Friend Action */ }) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Color(0xFF10B981))
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))
        Text("Friends List", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(friends) { friend ->
                FriendCard(friend)
            }
        }
    }
}

@Composable
fun FriendCard(friend: Friend) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Surface(modifier = Modifier.size(48.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray)
                    }
                }
                if (friend.isOnline) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color.Green)
                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                            .align(Alignment.BottomEnd)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(friend.name, fontWeight = FontWeight.Bold)
                Text("Level ${friend.level} Chef", fontSize = 12.sp, color = Color.Gray)
            }
            if (friend.status == "Pending") {
                Button(
                    onClick = { /* Accept */ },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Accept", fontSize = 12.sp)
                }
            } else {
                IconButton(onClick = { /* Message */ }) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun SettingsView(
    currentLanguage: String,
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onLanguageClick: () -> Unit,
    onEditProfile: () -> Unit,
    isHighContrast: Boolean = false,
    onHighContrastChange: (Boolean) -> Unit = {},
    isColorBlindMode: Boolean = false,
    onColorBlindModeChange: (Boolean) -> Unit = {},
    isLargeText: Boolean = false,
    onLargeTextChange: (Boolean) -> Unit = {}
) {
    Column {
        SettingsHeader("Account")
        SettingsItem(Icons.Default.Person, "Edit Profile", onClick = onEditProfile)
        SettingsItem(Icons.Default.Email, "Email Notifications", hasSwitch = true)

        SettingsHeader("Preferences")
        SettingsItem(Icons.Default.Language, "Language", secondaryText = currentLanguage, onClick = onLanguageClick)
        SettingsItem(
            Icons.Default.DarkMode,
            "Dark Mode",
            hasSwitch = true,
            switchChecked = isDarkMode,
            onSwitchChange = onDarkModeChange
        )

        SettingsHeader("Accessibility")
        SettingsItem(
            Icons.Default.Contrast,
            "High Contrast",
            secondaryText = null,
            hasSwitch = true,
            switchChecked = isHighContrast,
            onSwitchChange = onHighContrastChange
        )
        SettingsItem(
            Icons.Default.Palette,
            "Color Blind Friendly",
            secondaryText = null,
            hasSwitch = true,
            switchChecked = isColorBlindMode,
            onSwitchChange = onColorBlindModeChange
        )
        SettingsItem(
            Icons.Default.TextFields,
            "Large Text",
            secondaryText = null,
            hasSwitch = true,
            switchChecked = isLargeText,
            onSwitchChange = onLargeTextChange
        )

        SettingsHeader("Support")
        SettingsItem(Icons.Default.Help, "Help Center")
        SettingsItem(Icons.Default.Info, "About Chomp")

        Spacer(modifier = Modifier.height(32.dp))
        TextButton(
            onClick = { /* Logout */ },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
        ) {
            Text("Log Out")
        }
    }
}

@Composable
fun SettingsHeader(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp),
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF10B981)
    )
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    secondaryText: String? = null,
    hasSwitch: Boolean = false,
    switchChecked: Boolean = false,
    onSwitchChange: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    var checkedState by remember(switchChecked) { mutableStateOf(switchChecked) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null || hasSwitch) { 
                if (hasSwitch) {
                    val newState = !checkedState
                    checkedState = newState
                    onSwitchChange?.invoke(newState)
                }
                onClick?.invoke() 
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, modifier = Modifier.weight(1f), fontSize = 16.sp)
        if (secondaryText != null) {
            Text(secondaryText, color = Color.Gray, fontSize = 14.sp)
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
        } else if (hasSwitch) {
            Switch(
                checked = checkedState, 
                onCheckedChange = { 
                    checkedState = it
                    onSwitchChange?.invoke(it)
                }
            )
        } else {
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
        }
    }
}
