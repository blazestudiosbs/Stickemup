package com.example.stickemup.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun CreditsScreen(onBack: () -> Unit) {
    val scrollState = rememberScrollState()
    val totalHeight = 2000 // Arbitrary height for auto-scroll simulation
    
    LaunchedEffect(Unit) {
        // Simple auto-scroll effect
        while (scrollState.value < scrollState.maxValue) {
            scrollState.animateScrollTo(
                scrollState.value + 2,
                animationSpec = tween(durationMillis = 16, easing = LinearEasing)
            )
            delay(16)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A1A1A), Color(0xFF000000))
                )
            )
    ) {
        val isLandscape = maxWidth > maxHeight
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = if (isLandscape) 40.dp else 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "STICK 'EM UP",
                fontSize = if (isLandscape) 32.sp else 40.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(if (isLandscape) 30.dp else 60.dp))
            
            CreditSection("DEVELOPMENT", "BlazestudiosBS")
            CreditSection("DESIGN & ART", "BlazestudiosBS")
            CreditSection("AUDIO & MUSIC", "BlazestudiosBS")
            CreditSection("LEVEL DESIGN", "BlazestudiosBS")
            
            Spacer(modifier = Modifier.height(40.dp))
            
            Text(
                text = "SPECIAL THANKS",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "To all the players who made it to the end.\nKeep on sticking!",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(100.dp))
            
            Text(
                text = "© 2024 BLAZESTUDIOSBS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Light,
                color = Color.White.copy(alpha = 0.4f)
            )
            
            Spacer(modifier = Modifier.height(300.dp)) // Padding at bottom for scroll
        }
        
        // Back Button
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .safeDrawingPadding()
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
    }
}

@Composable
fun CreditSection(title: String, name: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = 16.dp)
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.6f),
            letterSpacing = 2.sp
        )
        Text(
            text = name,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
    }
}
