package com.example.chomp

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.chomp.ui.theme.ChompTheme
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val pendingDeepLink = mutableStateOf<Uri?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.data?.takeIf { it.scheme == "chomp" }?.let {
            pendingDeepLink.value = it
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        intent?.data?.takeIf { it.scheme == "chomp" }?.let {
            pendingDeepLink.value = it
        }
        setContent {
            var darkTheme by remember { mutableStateOf(false) }
            var highContrast by remember { mutableStateOf(false) }
            var colorBlindMode by remember { mutableStateOf(false) }
            var largeText by remember { mutableStateOf(false) }
            var userLanguage by remember { mutableStateOf("English") }
            var userPhoto by remember { mutableStateOf<Bitmap?>(null) }

            ChompTheme(
                darkTheme = darkTheme,
                highContrast = highContrast,
                colorBlindMode = colorBlindMode,
                largeText = largeText
            ) {
                var currentScreen by remember { mutableStateOf("auth") }
                var selectedLesson by remember { mutableStateOf("basics") }
                var selectedGameType by remember { mutableStateOf("ingredients") }
                var userName by remember { mutableStateOf("") }
                
                // Persistence Emulation
                var xp by remember { mutableIntStateOf(2450) }
                var streak by remember { mutableIntStateOf(5) }
                var completedLessons by remember { mutableStateOf(setOf<String>()) }
                var completedGames by remember { mutableStateOf(setOf<String>()) }
                var completedRecipes by remember { mutableStateOf(setOf<String>()) }

                val level = (xp / 1000) + 1

                val scope = rememberCoroutineScope()
                val incomingUri = pendingDeepLink.value
                LaunchedEffect(incomingUri) {
                    val uri = incomingUri ?: return@LaunchedEffect
                    // Android sometimes doesn't populate Uri.fragment for custom schemes,
                    // so fall back to manual string splitting.
                    val fragment = uri.fragment
                        ?: uri.toString().substringAfter("#", "")
                    if (fragment.isNotEmpty()) {
                        scope.launch {
                            try {
                                SupabaseManager.client.auth.parseFragmentAndImportSession(fragment)
                                val user = SupabaseManager.client.auth.currentUserOrNull()
                                if (user != null) {
                                    val meta = user.userMetadata
                                    userName = meta?.get("full_name")
                                        ?.toString()?.removeSurrounding("\"")
                                        ?: "Chef"
                                    currentScreen = "home"
                                }
                            } catch (_: Exception) { }
                            pendingDeepLink.value = null
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (currentScreen == "home" || currentScreen == "lessons" || 
                            currentScreen == "achievements" || currentScreen == "profile") {
                            ChompBottomNavigation(
                                currentRoute = currentScreen,
                                onNavigate = { screen -> currentScreen = screen }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            "auth" -> {
                                AuthScreen(
                                    onAuthSuccess = { name, email ->
                                        userName = name
                                        currentScreen = "home"
                                    }
                                )
                            }
                            "home" -> {
                                DashboardScreen(
                                    xp = xp,
                                    level = level,
                                    streak = streak,
                                    userName = userName,
                                    onContinueLesson = { lessonId ->
                                        selectedLesson = lessonId
                                        currentScreen = "lesson_detail"
                                    },
                                    onProfileClick = { currentScreen = "profile" }
                                )
                            }
                            "lessons" -> {
                                HomeScreen(
                                    xp = xp,
                                    level = level,
                                    streak = streak,
                                    completedLessons = completedLessons,
                                    onLessonSelect = { lessonId ->
                                        selectedLesson = lessonId
                                        currentScreen = "lesson_detail"
                                    },
                                    onProfileClick = { currentScreen = "profile" }
                                )
                            }
                            "profile" -> {
                                ProfileScreen(
                                    userName = userName,
                                    userPhoto = userPhoto,
                                    xp = xp,
                                    level = level,
                                    streak = streak,
                                    onPhotoChange = { userPhoto = it },
                                    onNavigate = { screen -> currentScreen = screen },
                                    onLogout = { currentScreen = "auth" },
                                    onSettingsClick = { currentScreen = "social_settings" }
                                )
                            }
                            "social_settings" -> {
                                SocialSettingsScreen(
                                    isDarkMode = darkTheme,
                                    onDarkModeChange = { darkTheme = it },
                                    currentLanguage = userLanguage,
                                    onLanguageChange = { userLanguage = it },
                                    onEditProfile = { currentScreen = "profile" },
                                    onBack = { currentScreen = "profile" },
                                    isHighContrast = highContrast,
                                    onHighContrastChange = { highContrast = it },
                                    isColorBlindMode = colorBlindMode,
                                    onColorBlindModeChange = { colorBlindMode = it },
                                    isLargeText = largeText,
                                    onLargeTextChange = { largeText = it }
                                )
                            }
                            "achievements" -> {
                                AchievementsScreen(
                                    onBack = { currentScreen = "home" }
                                )
                            }
                            "lesson_detail" -> {
                                LessonDetailScreen(
                                    lessonName = selectedLesson,
                                    completedGames = completedGames,
                                    onStartGame = { gameId ->
                                        if (gameId == "theory") {
                                            currentScreen = "theory"
                                        } else if (gameId == "cooking-irl") {
                                            currentScreen = "cooking_irl"
                                        } else {
                                            selectedGameType = gameId
                                            currentScreen = "mini_game"
                                        }
                                    },
                                    onNavigateBack = { currentScreen = "home" }
                                )
                            }
                            "theory" -> {
                                TheoryScreen(
                                    title = "Knife Safety Basics",
                                    onComplete = { 
                                        xp += 50
                                        completedGames = completedGames + "theory"
                                        currentScreen = "lesson_detail" 
                                    }
                                )
                            }
                            "mini_game" -> {
                                MiniGame(
                                    gameType = selectedGameType,
                                    lessonName = selectedLesson,
                                    completedRecipes = completedRecipes,
                                    onNavigate = { screen, recipeId ->
                                        if (screen == "lesson") {
                                            val isNew = selectedGameType !in completedGames
                                            xp += if (isNew) 150 else 30
                                            completedGames = completedGames + selectedGameType
                                            recipeId?.let { completedRecipes = completedRecipes + it }
                                            currentScreen = "lesson_detail"
                                        }
                                    }
                                )
                            }
                            "cooking_irl" -> {
                                CookingIRL(
                                    lessonName = selectedLesson,
                                    onNavigate = { screen ->
                                        if (screen == "home") {
                                            xp += 750
                                            completedLessons = completedLessons + selectedLesson
                                            currentScreen = "home"
                                        } else if (screen == "lesson") {
                                            xp += 750
                                            completedLessons = completedLessons + selectedLesson
                                            currentScreen = "lesson_detail"
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
