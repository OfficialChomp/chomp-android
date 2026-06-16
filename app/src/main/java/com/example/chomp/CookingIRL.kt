package com.example.chomp

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class RecipeStep(
    val title: String,
    val description: String,
    val tip: String
)

data class ExpectedImage(
    val description: String,
    val keywords: List<String>
)

data class IRLRecipe(
    val id: String,
    val name: String,
    val difficulty: String,
    val time: String,
    val serves: String,
    val expectedImage: ExpectedImage,
    val ingredients: List<String>,
    val steps: List<RecipeStep>
)

val irlRecipes = mapOf(
    "vietnamese" to IRLRecipe(
        id = "vietnamese",
        name = "Traditional Pho Bo",
        difficulty = "Intermediate",
        time = "3-4 hours",
        serves = "4-6 people",
        expectedImage = ExpectedImage(
            description = "A bowl of pho with clear broth, rice noodles, thin beef slices, fresh herbs, and bean sprouts",
            keywords = listOf("pho", "noodles", "broth", "beef", "herbs", "vietnamese", "soup", "bowl")
        ),
        ingredients = listOf(
            "2 lbs beef bones", "1 lb beef brisket", "1 onion, halved", "3-inch piece ginger",
            "5 star anise", "1 cinnamon stick", "1 tbsp coriander seeds", "1 tsp fennel seeds",
            "6 cloves", "1 tbsp salt", "2 tbsp fish sauce", "1 tbsp sugar", "Rice noodles",
            "Thin beef slices", "Fresh herbs (cilantro, Thai basil, mint)", "Bean sprouts",
            "Lime wedges", "Sliced jalapeños"
        ),
        steps = listOf(
            RecipeStep(
                "Prepare the bones",
                "Rinse beef bones and brisket under cold water. Place in a large pot and cover with water. Bring to boil for 5 minutes, then drain and rinse again.",
                "This removes impurities for a clearer broth"
            ),
            RecipeStep(
                "Char the aromatics",
                "Char the onion and ginger over an open flame or under the broiler until fragrant and slightly blackened.",
                "Charring adds depth and smokiness to the broth"
            ),
            RecipeStep(
                "Toast the spices",
                "In a dry pan, toast star anise, cinnamon, coriander, fennel, and cloves for 2-3 minutes until fragrant.",
                "Toasting releases essential oils in the spices"
            ),
            RecipeStep(
                "Start the broth",
                "Return bones and brisket to pot. Add charred onion, ginger, and toasted spices. Cover with 4 quarts water and bring to boil.",
                "Keep the heat low to maintain a gentle simmer"
            ),
            RecipeStep(
                "Simmer the broth",
                "Reduce heat and simmer for 3-4 hours, skimming foam regularly. Add salt, fish sauce, and sugar in the last hour.",
                "The longer you simmer, the richer the flavor"
            ),
            RecipeStep(
                "Prepare noodles and garnishes",
                "Cook rice noodles according to package directions. Slice beef thinly. Prepare fresh herbs, bean sprouts, and lime wedges.",
                "Have everything ready before serving - pho is best served immediately"
            ),
            RecipeStep(
                "Assemble and serve",
                "Place noodles in bowls, top with beef slices, and ladle hot broth over. Serve with herbs and condiments on the side.",
                "The hot broth will cook the thin beef slices"
            )
        )
    ),
    "basics" to IRLRecipe(
        id = "basics",
        name = "Perfect Scrambled Eggs",
        difficulty = "Beginner",
        time = "10 minutes",
        serves = "2 people",
        expectedImage = ExpectedImage(
            description = "Fluffy, creamy scrambled eggs on a plate, golden yellow color, garnished with chives",
            keywords = listOf("scrambled eggs", "fluffy", "creamy", "yellow", "eggs", "breakfast", "plate")
        ),
        ingredients = listOf(
            "6 large eggs", "2 tbsp butter", "2 tbsp heavy cream", "Salt to taste",
            "Black pepper to taste", "Chives for garnish"
        ),
        steps = listOf(
            RecipeStep(
                "Crack and whisk eggs",
                "Crack eggs into a bowl and whisk vigorously until well combined and slightly frothy.",
                "Whisking incorporates air for fluffier eggs"
            ),
            RecipeStep(
                "Heat the pan",
                "Heat a non-stick pan over medium-low heat. Add butter and let it melt completely.",
                "Low heat is key - high heat will make tough, rubbery eggs"
            ),
            RecipeStep(
                "Add eggs to pan",
                "Pour whisked eggs into the pan and let them sit for 20 seconds without stirring.",
                "Patience is important - don't rush the process"
            ),
            RecipeStep(
                "Gently scramble",
                "Using a spatula, gently push eggs from edges to center, tilting pan to let uncooked egg flow underneath.",
                "Keep the eggs moving but don't over-stir"
            ),
            RecipeStep(
                "Add cream and season",
                "When eggs are almost set but still slightly wet, add cream, salt, and pepper. Remove from heat.",
                "The residual heat will finish cooking the eggs"
            ),
            RecipeStep(
                "Serve immediately",
                "Transfer to plates and garnish with chopped chives. Serve immediately while hot and creamy.",
                "Scrambled eggs continue cooking even off the heat"
            )
        )
    )
)

enum class ScreenState {
    COOKING, VERIFICATION, COMPLETION
}

enum class VerificationStatus {
    PENDING, APPROVED, REJECTED
}

@Composable
fun CookingIRL(
    lessonName: String,
    onNavigate: (String) -> Unit
) {
    val recipe = irlRecipes[lessonName] ?: irlRecipes["basics"]!!
    var currentStep by remember { mutableIntStateOf(0) }
    var completedSteps by remember { mutableStateOf(setOf<Int>()) }
    var photos by remember { mutableStateOf(listOf<Bitmap>()) }
    var screenState by remember { mutableStateOf(ScreenState.COOKING) }
    var finalPhoto by remember { mutableStateOf<Bitmap?>(null) }
    var verificationStatus by remember { mutableStateOf<VerificationStatus?>(null) }
    var verificationFeedback by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()

    val progressLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let { photos = photos + it }
    }

    val finalPhotoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let {
            finalPhoto = it
            verificationStatus = VerificationStatus.PENDING
            scope.launch {
                delay(2000)
                val random = Math.random()
                if (random > 0.7) {
                    verificationStatus = VerificationStatus.APPROVED
                    verificationFeedback = "Excellent! Your ${recipe.name} looks delicious and matches the expected presentation perfectly. Great job on the plating and garnishing!"
                    delay(2000)
                    screenState = ScreenState.COMPLETION
                } else if (random > 0.4) {
                    verificationStatus = VerificationStatus.REJECTED
                    verificationFeedback = "Good effort! Your dish looks tasty, but it doesn't quite match the expected ${recipe.name}. Try again with better lighting and make sure all key ingredients are visible."
                } else {
                    verificationStatus = VerificationStatus.REJECTED
                    verificationFeedback = "We couldn't clearly identify your ${recipe.name}. Please retake the photo with better lighting, closer to the dish, and ensure all components are visible."
                }
            }
        }
    }

    when (screenState) {
        ScreenState.COOKING -> {
            CookingStepsScreen(
                recipe = recipe,
                currentStep = currentStep,
                completedSteps = completedSteps,
                photos = photos,
                onStepChange = { currentStep = it },
                onStepComplete = { 
                    completedSteps = completedSteps + it
                    if (completedSteps.size == recipe.steps.size) {
                        screenState = ScreenState.VERIFICATION
                    }
                },
                onTakePhoto = { progressLauncher.launch() },
                onBack = { onNavigate("lesson") }
            )
        }
        ScreenState.VERIFICATION -> {
            VerificationScreen(
                recipe = recipe,
                finalPhoto = finalPhoto,
                status = verificationStatus,
                feedback = verificationFeedback,
                onTakePhoto = { finalPhotoLauncher.launch() },
                onRetake = {
                    finalPhoto = null
                    verificationStatus = null
                    verificationFeedback = ""
                    finalPhotoLauncher.launch()
                },
                onBack = { screenState = ScreenState.COOKING }
            )
        }
        ScreenState.COMPLETION -> {
            CompletionScreen(
                recipe = recipe,
                finalPhoto = finalPhoto,
                onHome = { onNavigate("home") }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CookingStepsScreen(
    recipe: IRLRecipe,
    currentStep: Int,
    completedSteps: Set<Int>,
    photos: List<Bitmap>,
    onStepChange: (Int) -> Unit,
    onStepComplete: (Int) -> Unit,
    onTakePhoto: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(Color(0xFF10B981))) {
                TopAppBar(
                    title = { Text(recipe.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(onClick = onTakePhoto) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = "Take Photo", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
                
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text(recipe.time, color = Color.White, fontSize = 14.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Group, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text(recipe.serves, color = Color.White, fontSize = 14.sp)
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            recipe.difficulty,
                            color = Color.White,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                
                val progress by animateFloatAsState(targetValue = completedSteps.size.toFloat() / recipe.steps.size)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    color = Color.White,
                    trackColor = Color(0xFF047857).copy(alpha = 0.5f),
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Step ${currentStep + 1} of ${recipe.steps.size}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { onStepComplete(currentStep) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        if (completedSteps.contains(currentStep)) Color(0xFF10B981) else Color(0xFFE5E7EB),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Complete Step",
                                    tint = if (completedSteps.contains(currentStep)) Color.White else Color(0xFF4B5563)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(recipe.steps[currentStep].title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(recipe.steps[currentStep].description, color = Color(0xFF374151))
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = Color(0xFFEFF6FF),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp)) {
                                Text("💡 ", fontSize = 14.sp)
                                Text(
                                    "Tip: ${recipe.steps[currentStep].tip}",
                                    fontSize = 14.sp,
                                    color = Color(0xFF1E40AF)
                                )
                            }
                        }
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onStepChange(currentStep - 1) },
                        enabled = currentStep > 0,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Previous")
                    }
                    Button(
                        onClick = { onStepChange(currentStep + 1) },
                        enabled = currentStep < recipe.steps.size - 1,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Next Step")
                    }
                }
            }

            if (completedSteps.size == recipe.steps.size) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        color = Color(0xFFECFDF5),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA7F3D0)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF059669))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("All steps completed!", fontWeight = FontWeight.Bold, color = Color(0xFF064E3B))
                                Text("Now take a photo of your finished dish for verification.", fontSize = 12.sp, color = Color(0xFF065F46))
                            }
                        }
                    }
                }
            }
            
            if (photos.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Your Progress Photos", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.height(100.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(photos) { bitmap ->
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationScreen(
    recipe: IRLRecipe,
    finalPhoto: Bitmap?,
    status: VerificationStatus?,
    feedback: String,
    onTakePhoto: () -> Unit,
    onRetake: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Photo Verification", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF10B981))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Show us your ${recipe.name}!", fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Take a clear photo of your finished dish for verification. Make sure it's well-lit and shows all the key components.",
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                color = Color(0xFFEFF6FF),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Expected: ${recipe.expectedImage.description}",
                    modifier = Modifier.padding(12.dp),
                    fontSize = 14.sp,
                    color = Color(0xFF1E40AF)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            if (finalPhoto == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(256.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF9FAFB))
                        .clickable { onTakePhoto() },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                        Text("Take Final Photo", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                        Text("Tap to open camera", fontSize = 14.sp, color = Color.LightGray)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(256.dp)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    Image(
                        bitmap = finalPhoto.asImageBitmap(),
                        contentDescription = "Final Dish",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    
                    when (status) {
                        VerificationStatus.PENDING -> {
                            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = Color.White)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Analyzing your dish...", color = Color.White)
                                }
                            }
                        }
                        VerificationStatus.APPROVED -> {
                            Box(modifier = Modifier.fillMaxSize().background(Color(0xFF10B981).copy(alpha = 0.9f)), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(64.dp))
                                    Text("Approved!", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        VerificationStatus.REJECTED -> {
                            Box(modifier = Modifier.fillMaxSize().background(Color.Red.copy(alpha = 0.9f)), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(64.dp))
                                    Text("Try Again", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        null -> {}
                    }
                }
                
                if (feedback.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        color = if (status == VerificationStatus.APPROVED) Color(0xFFF0FDF4) else Color(0xFFFEF2F2),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (status == VerificationStatus.APPROVED) Color(0xFFBBF7D0) else Color(0xFFFECACA)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            feedback,
                            modifier = Modifier.padding(12.dp),
                            fontSize = 14.sp,
                            color = if (status == VerificationStatus.APPROVED) Color(0xFF166534) else Color(0xFF991B1B)
                        )
                    }
                }
                
                if (status == VerificationStatus.REJECTED) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onRetake,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Retake Photo")
                    }
                }
            }
        }
    }
}

@Composable
fun CompletionScreen(
    recipe: IRLRecipe,
    finalPhoto: Bitmap?,
    onHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF10B981))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🎉", fontSize = 80.sp)
            Text("Cooking Approved!", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("You've successfully completed ${recipe.name}!", color = Color.White, fontSize = 20.sp, textAlign = TextAlign.Center)
            
            Spacer(modifier = Modifier.height(24.dp))
            Surface(
                color = Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("+750", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("XP Earned", color = Color.White, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🏆", fontSize = 24.sp)
                        Text("Master Chef", color = Color.White, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📸", fontSize = 24.sp)
                        Text("Photo Verified", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
            
            if (finalPhoto != null) {
                Spacer(modifier = Modifier.height(24.dp))
                Text("Your Approved Dish", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                Image(
                    bitmap = finalPhoto.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .size(192.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(4.dp, Color.White, RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onHome,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.width(200.dp)
            ) {
                Text("Back to Home")
            }
        }
    }
}
