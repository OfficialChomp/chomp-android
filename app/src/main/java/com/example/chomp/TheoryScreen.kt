package com.example.chomp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TheoryScreen(
    title: String,
    onComplete: () -> Unit
) {
    val scrollState = rememberScrollState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onComplete) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = Color.White
            ) {
                Button(
                    onClick = onComplete,
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Text("I've Read This", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp)
        ) {
            Text(
                "Mastering Your Knife",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF065F46)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            TheorySection(
                "1. The Claw Grip",
                "Keep your fingertips tucked in and use your knuckles to guide the blade. This prevents accidental cuts and gives you more control."
            )
            
            TheorySection(
                "2. The Pinch Grip",
                "Hold the handle with three fingers and pinch the base of the blade with your thumb and index finger. This is how pros get maximum stability."
            )
            
            TheorySection(
                "3. Secure Your Board",
                "Always place a damp paper towel under your cutting board to prevent it from sliding while you work."
            )
            
            TheorySection(
                "4. Sharpness is Safety",
                "A dull knife requires more force and is more likely to slip. Keep your tools sharp for a safer kitchen experience."
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Surface(
                color = Color(0xFFECFDF5),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("💡", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Did you know? Most kitchen accidents happen with dull knives, not sharp ones!",
                        fontSize = 14.sp,
                        color = Color(0xFF065F46)
                    )
                }
            }
        }
    }
}

@Composable
fun TheorySection(title: String, content: String) {
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF059669))
        Spacer(modifier = Modifier.height(8.dp))
        Text(content, fontSize = 16.sp, lineHeight = 24.sp, color = Color(0xFF374151))
    }
}
