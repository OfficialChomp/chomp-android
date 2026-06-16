package com.example.chomp

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Data Models
data class Ingredient(val id: String, val name: String, val correct: Boolean, val emoji: String, val color: Color)
data class Recipe(val id: String, val name: String, val icon: String, val ingredients: List<Ingredient>)
data class StepOrder(val id: String, val text: String, val correctPos: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiniGame(
    gameType: String = "ingredients",
    lessonName: String = "basics",
    completedRecipes: Set<String> = emptySet(),
    onNavigate: (String, String?) -> Unit
) {
    val scope = rememberCoroutineScope()
    
    // Using explicit state objects to avoid compiler inference issues that cause build failures
    val selectedRecipe = remember { mutableStateOf<Recipe?>(null) }
    val gameComplete = remember { mutableStateOf(false) }
    val feedback = remember { mutableStateOf<String?>(null) }
    val droppedIngredients = remember { mutableStateOf<Set<String>>(emptySet()) }

    // Comprehensive Recipe Repository
    val recipeRepo = remember {
        mapOf(
            "vietnamese" to listOf(
                Recipe("bun_bo_hue", "Bún Bò Huế", "🍲", listOf(
                    Ingredient("thick_noodles", "Thick Noodles", true, "🍜", Color(0xFFFFFBEB)),
                    Ingredient("beef_shank", "Beef Shank", true, "🥩", Color(0xFFFEF2F2)),
                    Ingredient("lemongrass", "Lemongrass", true, "🌿", Color(0xFFF0FDF4)),
                    Ingredient("shrimp_paste", "Shrimp Paste", true, "🥫", Color(0xFFFDF2F8)),
                    Ingredient("pork_knuckle", "Pork Knuckle", true, "🍖", Color(0xFFFFF1F2)),
                    Ingredient("cheese", "Cheese", false, "🧀", Color(0xFFFEFCE8))
                )),
                Recipe("pho", "Traditional Pho", "🍜", listOf(
                    Ingredient("rice_noodles", "Rice Noodles", true, "🍜", Color(0xFFFFFBEB)),
                    Ingredient("beef", "Beef Slices", true, "🥩", Color(0xFFFEF2F2)),
                    Ingredient("star_anise", "Star Anise", true, "🌟", Color(0xFFFDF2F8)),
                    Ingredient("ginger", "Ginger", true, "🪵", Color(0xFFFEF3C7)),
                    Ingredient("pasta", "Pasta", false, "🍝", Color(0xFFFFFBEB))
                )),
                Recipe("banh_mi", "Classic Bánh Mì", "🥖", listOf(
                    Ingredient("baguette", "Baguette", true, "🥖", Color(0xFFFEF3C7)),
                    Ingredient("pate", "Pâté", true, "🥫", Color(0xFFFDF2F8)),
                    Ingredient("daikon", "Pickled Daikon", true, "🥕", Color(0xFFF9FAFB)),
                    Ingredient("cilantro", "Cilantro", true, "🌿", Color(0xFFF0FDF4)),
                    Ingredient("mayo", "Mayo", false, "🍯", Color(0xFFFFFBEB))
                )),
                Recipe("banh_xeo", "Crispy Bánh Xèo", "🥞", listOf(
                    Ingredient("rice_flour", "Rice Flour", true, "🍚", Color(0xFFFFFBEB)),
                    Ingredient("turmeric", "Turmeric", true, "🟡", Color(0xFFFEF3C7)),
                    Ingredient("shrimp", "Shrimp", true, "🦐", Color(0xFFFEE2E2)),
                    Ingredient("sprouts", "Bean Sprouts", true, "🌱", Color(0xFFF0FDF4)),
                    Ingredient("pork", "Pork", true, "🥓", Color(0xFFFFF1F2)),
                    Ingredient("bread", "Bread", false, "🍞", Color(0xFFFFF7ED))
                )),
                Recipe("com_tam", "Cơm Tấm", "🍚", listOf(
                    Ingredient("broken_rice", "Broken Rice", true, "🍚", Color(0xFFFFFBEB)),
                    Ingredient("grilled_pork", "Pork Chop", true, "🍖", Color(0xFFFFF1F2)),
                    Ingredient("egg", "Fried Egg", true, "🍳", Color(0xFFFFF7ED)),
                    Ingredient("fish_sauce", "Fish Sauce", true, "🥣", Color(0xFFFEF3C7)),
                    Ingredient("noodles", "Noodles", false, "🍜", Color(0xFFFFFBEB))
                )),
                Recipe("bun_cha", "Hanoi Bún Chả", "🍖", listOf(
                    Ingredient("pork_patties", "Pork Patties", true, "🍖", Color(0xFFFFF1F2)),
                    Ingredient("vermicelli", "Rice Vermicelli", true, "🍜", Color(0xFFFFFBEB)),
                    Ingredient("nuoc_cham", "Dipping Sauce", true, "🥣", Color(0xFFFEF3C7)),
                    Ingredient("garlic", "Garlic", true, "🧄", Color(0xFFF9FAFB)),
                    Ingredient("milk", "Milk", false, "🥛", Color(0xFFF8FAFC))
                )),
                Recipe("goi_cuon", "Fresh Spring Rolls", "🌯", listOf(
                    Ingredient("rice_paper", "Rice Paper", true, "📄", Color(0xFFFFF7ED)),
                    Ingredient("shrimp", "Boiled Shrimp", true, "🦐", Color(0xFFFEE2E2)),
                    Ingredient("mint", "Fresh Mint", true, "🌿", Color(0xFFF0FDF4)),
                    Ingredient("pork", "Sliced Pork", true, "🥓", Color(0xFFFFF1F2)),
                    Ingredient("tortilla", "Tortilla", false, "🫓", Color(0xFFFFF7ED))
                )),
                Recipe("cha_ca", "Chả Cá Lã Vọng", "🐟", listOf(
                    Ingredient("turmeric_fish", "Turmeric Fish", true, "🐟", Color(0xFFD1FAE5)),
                    Ingredient("dill", "Dill", true, "🌿", Color(0xFFF0FDF4)),
                    Ingredient("scallions", "Scallions", true, "🌱", Color(0xFFF0FDF4)),
                    Ingredient("peanuts", "Roasted Peanuts", true, "🥜", Color(0xFFFEF3C7)),
                    Ingredient("shrimp_paste", "Shrimp Paste", true, "🥫", Color(0xFFFDF2F8)),
                    Ingredient("chicken", "Chicken", false, "🍗", Color(0xFFFEF2F2))
                )),
                Recipe("banh_cuon", "Steamed Bánh Cuốn", "🍱", listOf(
                    Ingredient("rice_sheet", "Rice Sheet", true, "📜", Color(0xFFFFFBEB)),
                    Ingredient("minced_pork", "Minced Pork", true, "🍖", Color(0xFFFFF1F2)),
                    Ingredient("wood_ear", "Wood Ear Mushroom", true, "🍄", Color(0xFFF9FAFB)),
                    Ingredient("shallots", "Fried Shallots", true, "🧅", Color(0xFFFEF3C7)),
                    Ingredient("ham", "Ham", false, "🍖", Color(0xFFFFF1F2))
                )),
                Recipe("bun_thit_nuong", "Bún Thịt Nướng", "🍜", listOf(
                    Ingredient("pork_grill", "Grilled Pork", true, "🍖", Color(0xFFFFF1F2)),
                    Ingredient("vermicelli", "Vermicelli", true, "🍜", Color(0xFFFFFBEB)),
                    Ingredient("peanuts", "Peanuts", true, "🥜", Color(0xFFFEF3C7)),
                    Ingredient("carrots", "Pickled Carrots", true, "🥕", Color(0xFFF9FAFB)),
                    Ingredient("sugar", "Sugar", false, "🍬", Color(0xFFFDF2F8))
                ))
            ),
            "basics" to listOf(
                Recipe("scrambled_eggs", "Perfect Scrambled Eggs", "🍳", listOf(
                    Ingredient("eggs", "Farm Eggs", true, "🥚", Color(0xFFFFF7ED)),
                    Ingredient("butter", "Butter", true, "🧈", Color(0xFFFEF3C7)),
                    Ingredient("salt", "Sea Salt", true, "🧂", Color(0xFFF9FAFB)),
                    Ingredient("sugar", "Sugar", false, "🍬", Color(0xFFFDF2F8))
                )),
                Recipe("toast", "Avocado Toast", "🥑", listOf(
                    Ingredient("bread", "Sourdough", true, "🍞", Color(0xFFFFF7ED)),
                    Ingredient("avocado", "Ripe Avocado", true, "🥑", Color(0xFFF0FDF4)),
                    Ingredient("oil", "Olive Oil", true, "🫗", Color(0xFFFEF3C7)),
                    Ingredient("jam", "Jam", false, "🍓", Color(0xFFFEF2F2))
                ))
            ),
            "italian" to listOf(
                Recipe("carbonara", "Classic Carbonara", "🍝", listOf(
                    Ingredient("pasta", "Spaghetti", true, "🍝", Color(0xFFFFFBEB)),
                    Ingredient("eggs", "Egg Yolks", true, "🥚", Color(0xFFFFF7ED)),
                    Ingredient("pecorino", "Pecorino", true, "🧀", Color(0xFFFEFCE8)),
                    Ingredient("guanciale", "Guanciale", true, "🥓", Color(0xFFFFF1F2)),
                    Ingredient("cream", "Heavy Cream", false, "🥛", Color(0xFFF8FAFC))
                ))
            )
        )
    }

    val currentRecipes = recipeRepo[lessonName] ?: recipeRepo["basics"]!!

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    val recipe = selectedRecipe.value
                    Text(
                        if (gameType == "steps") "Master the Steps" 
                        else if (recipe == null) "Choose a Dish" 
                        else recipe.name, 
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { 
                        if (selectedRecipe.value != null) {
                            selectedRecipe.value = null
                            droppedIngredients.value = emptySet()
                            gameComplete.value = false
                        } else onNavigate("lesson", null) 
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize().background(Color(0xFFF8FAFC))) {
            when (gameType) {
                "ingredients" -> {
                    val recipe = selectedRecipe.value
                    if (recipe == null) {
                        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(items = currentRecipes) { r ->
                                val isDone = r.id in completedRecipes
                                RecipeCard(r, isCompleted = isDone) {
                                    selectedRecipe.value = r
                                    droppedIngredients.value = emptySet()
                                    gameComplete.value = false
                                }
                            }
                        }
                    } else {
                        IngredientsGameUI(
                            ingredients = recipe.ingredients,
                            dropped = droppedIngredients.value,
                            onIngredientClick = { ingredient ->
                                if (ingredient.correct) {
                                    droppedIngredients.value = droppedIngredients.value + ingredient.id
                                    feedback.value = "correct"
                                    if (droppedIngredients.value.size == recipe.ingredients.count { it.correct }) {
                                        gameComplete.value = true
                                    }
                                } else {
                                    feedback.value = "incorrect"
                                }
                                scope.launch { delay(800); feedback.value = null }
                            }
                        )
                    }
                }
                "steps" -> {
                    StepsOrderingGameUI(lessonName = lessonName, onComplete = { gameComplete.value = true })
                }
            }

            // Feedback Overlay
            AnimatedVisibility(
                visible = feedback.value != null,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut(),
                modifier = Modifier.align(Alignment.Center)
            ) {
                val fb = feedback.value
                Surface(
                    shape = CircleShape,
                    color = if (fb == "correct") Color(0xFF10B981) else Color(0xFFEF4444),
                    modifier = Modifier.size(120.dp).shadow(12.dp, CircleShape)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (fb == "correct") Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(80.dp)
                        )
                    }
                }
            }

            if (gameComplete.value) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                        Text("Skill Mastered!", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(32.dp))
                        Text(selectedRecipe.value?.icon ?: "⭐", fontSize = 100.sp)
                        Spacer(modifier = Modifier.height(48.dp))
                        Button(
                            onClick = { 
                                val recipeId = selectedRecipe.value?.id
                                onNavigate("lesson", recipeId) 
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Collect 50 XP", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecipeCard(recipe: Recipe, isCompleted: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(64.dp), color = Color(0xFFF1F5F9), shape = RoundedCornerShape(16.dp)) {
                Box(contentAlignment = Alignment.Center) { Text(recipe.icon, fontSize = 32.sp) }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(recipe.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1E293B))
                Text("${recipe.ingredients.count { it.correct }} items to find", fontSize = 14.sp, color = Color.Gray)
            }
            if (isCompleted) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = Color(0xFF10B981), modifier = Modifier.size(28.dp))
            } else {
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
            }
        }
    }
}

@Composable
fun IngredientsGameUI(ingredients: List<Ingredient>, dropped: Set<String>, onIngredientClick: (Ingredient) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
        val filtered = ingredients.filter { it.id !in dropped }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(320.dp).padding(16.dp)
        ) {
            items(items = filtered) { ingredient ->
                HD_IngredientCard(ingredient) { onIngredientClick(ingredient) }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Box(modifier = Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.BottomCenter) {
            Box(modifier = Modifier.size(200.dp, 20.dp).background(Color.Black.copy(alpha = 0.1f), CircleShape).align(Alignment.BottomCenter))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(modifier = Modifier.offset(y = 10.dp)) {
                    Surface(modifier = Modifier.size(40.dp, 15.dp), color = Color(0xFF1E293B), shape = RoundedCornerShape(8.dp)) {}
                    Spacer(modifier = Modifier.width(160.dp))
                    Surface(modifier = Modifier.size(40.dp, 15.dp), color = Color(0xFF1E293B), shape = RoundedCornerShape(8.dp)) {}
                }
                Surface(modifier = Modifier.size(200.dp, 160.dp), color = Color(0xFF475569), shape = RoundedCornerShape(bottomStart = 80.dp, bottomEnd = 80.dp, topStart = 12.dp, topEnd = 12.dp)) {
                    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF64748B), Color(0xFF334155))))) {
                        Text("COOKING POT", modifier = Modifier.align(Alignment.Center).padding(bottom = 20.dp), color = Color.White.copy(alpha = 0.2f), fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun HD_IngredientCard(ingredient: Ingredient, onClick: () -> Unit) {
    var isPopped by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isPopped) 1.2f else 1.0f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow), label = "pop")
    Card(modifier = Modifier.fillMaxWidth().height(110.dp).graphicsLayer(scaleX = scale, scaleY = scale).clickable { isPopped = true; onClick() }.shadow(4.dp, RoundedCornerShape(20.dp)), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Surface(modifier = Modifier.size(48.dp), color = ingredient.color, shape = CircleShape) { Box(contentAlignment = Alignment.Center) { Text(ingredient.emoji, fontSize = 28.sp) } }
            Spacer(modifier = Modifier.height(8.dp))
            Text(ingredient.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF334155))
        }
    }
    LaunchedEffect(isPopped) { if (isPopped) { delay(150); isPopped = false } }
}

@Composable
fun StepsOrderingGameUI(lessonName: String, onComplete: () -> Unit) {
    val stepRepo = mapOf(
        "vietnamese" to listOf(
            StepOrder("1", "Char onions and ginger", 0),
            StepOrder("2", "Simmer beef bones", 1),
            StepOrder("3", "Flash-cook beef slices", 2),
            StepOrder("4", "Garnish with herbs", 3)
        ),
        "basics" to listOf(
            StepOrder("1", "Clean the workstation", 0),
            StepOrder("2", "Peel the vegetables", 1),
            StepOrder("3", "Slice into uniform sticks", 2),
            StepOrder("4", "Dice into even cubes", 3)
        )
    )
    val initialSteps = remember(lessonName) { 
        val steps = (stepRepo[lessonName] ?: stepRepo["basics"]!!).shuffled()
        mutableStateListOf<StepOrder>().apply { addAll(steps) } 
    }
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Sort the sequence!", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(24.dp))
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(initialSteps.size) { index ->
                val step = initialSteps[index]
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp) ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(modifier = Modifier.size(32.dp), color = Color(0xFFF1F5F9), shape = CircleShape) { Box(contentAlignment = Alignment.Center) { Text("${index + 1}", fontWeight = FontWeight.Bold) } }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(step.text, modifier = Modifier.weight(1f))
                        Column {
                            IconButton(onClick = { if (index > 0) { val t = initialSteps[index]; initialSteps[index] = initialSteps[index-1]; initialSteps[index-1] = t } }) { Icon(Icons.Default.ArrowUpward, null, modifier = Modifier.size(20.dp)) }
                            IconButton(onClick = { if (index < initialSteps.size - 1) { val t = initialSteps[index]; initialSteps[index] = initialSteps[index+1]; initialSteps[index+1] = t } }) { Icon(Icons.Default.ArrowDownward, null, modifier = Modifier.size(20.dp)) }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { if (initialSteps.indices.all { initialSteps[it].correctPos == it }) onComplete() }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F2937))) { Text("Verify Sequence", fontWeight = FontWeight.Bold) }
    }
}
