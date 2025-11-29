package com.example.myapplication.ui.screens.login

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.PrimaryGreen
import kotlin.math.roundToInt

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    // Animated Background Blobs - Vivid and Fast
    val infiniteTransition = rememberInfiniteTransition(label = "blobs")
    val offset1 by infiniteTransition.animateFloat(
        initialValue = -150f, targetValue = 250f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Reverse),
        label = "blob1"
    )
    val offset2 by infiniteTransition.animateFloat(
        initialValue = -150f, targetValue = 150f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Reverse),
        label = "blob2"
    )
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.3f,
        animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing), RepeatMode.Reverse),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)) 
    ) {
        // Blobs with MAX Opacity for visibility
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFF00E676).copy(alpha = 0.5f),
                radius = 450f * scale,
                center = Offset(size.width * 0.2f + offset1, size.height * 0.3f + offset2)
            )
            drawCircle(
                color = Color(0xFF2979FF).copy(alpha = 0.5f), // Blue for Google hint
                radius = 350f * scale,
                center = Offset(size.width * 0.8f - offset2, size.height * 0.6f - offset1)
            )
            drawCircle(
                color = Color(0xFFFFEA00).copy(alpha = 0.4f), // Yellow for Google hint
                radius = 500f,
                center = Offset(size.width * 0.5f, size.height)
            )
        }
        
        // Dark Glass Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                ))
        )

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))
            
            // Logo Area
            Surface(
                modifier = Modifier.size(100.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.1f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("N", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Nutrify",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
            Text(
                text = "Your AI Health Companion",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.weight(1f))

            // Google Swipe Button
            GoogleSwipeButton(onLoginSuccess = onLoginSuccess)
            
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun GoogleSwipeButton(onLoginSuccess: () -> Unit) {
    val width = 320.dp
    val height = 72.dp
    val thumbSize = 60.dp
    val padding = 6.dp
    
    val density = LocalDensity.current
    val maxDragPx = with(density) { (width - thumbSize - (padding * 2)).toPx() }
    
    var offsetX by remember { mutableStateOf(0f) }
    
    // Shimmer
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerX by infiniteTransition.animateFloat(
        initialValue = -200f, targetValue = 800f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
        label = "shimmerX"
    )

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(Color.White.copy(alpha = 0.1f)) // Glass track
            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(height / 2))
            .padding(padding)
    ) {
        // Track Text
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Slide to sign in with Google",
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.alpha(1f - (offsetX / maxDragPx))
            )
            
            // Shimmer text overlay
            Text(
                text = "Slide to sign in with Google",
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .alpha(0.5f)
                    .graphicsLayer { translationX = shimmerX }
            )
        }

        // Google Thumb
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .size(thumbSize)
                .shadow(8.dp, CircleShape)
                .background(Color.White, CircleShape)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        val newOffset = offsetX + delta
                        offsetX = newOffset.coerceIn(0f, maxDragPx)
                    },
                    onDragStopped = {
                        if (offsetX > maxDragPx * 0.7) {
                            offsetX = maxDragPx
                            onLoginSuccess()
                        } else {
                            offsetX = 0f
                        }
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            // Simulated Google "G"
            Text(
                text = "G",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4285F4) // Google Blue
            )
        }
    }
}
