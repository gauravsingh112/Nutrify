package com.example.myapplication.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.UserData
import com.example.myapplication.ui.theme.PrimaryGreen
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit
) {
    // Read from global data store
    var height by remember { mutableStateOf(UserData.height) }
    var weight by remember { mutableStateOf(UserData.weight) }
    var sleep by remember { mutableStateOf(UserData.sleepGoal.toFloat()) }
    var isEditing by remember { mutableStateOf(false) }

    fun save() {
        UserData.height = height
        UserData.weight = weight
        UserData.sleepGoal = sleep.toInt()
        UserData.calculateGoals()
        isEditing = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Theme Toggle
                    val rotation by animateFloatAsState(targetValue = if (isDarkTheme) 180f else 0f, label = "rotation")
                    IconButton(onClick = onThemeToggle) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.Check else Icons.Default.Star,
                            contentDescription = "Toggle Theme",
                            modifier = Modifier.rotate(rotation)
                        )
                    }

                    // Edit/Save Toggle
                    IconButton(
                        onClick = { 
                            if (isEditing) save() else isEditing = true 
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (isEditing) PrimaryGreen else Color.Transparent,
                            contentColor = if (isEditing) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Icon(
                            imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                            contentDescription = if (isEditing) "Save" else "Edit"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Header
            ProfileHeader()

            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Text(
                text = "Your Stats",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Interactive Inputs
            InteractiveInputCard(
                icon = "📏",
                title = "Height",
                value = height,
                onValueChange = { height = it },
                unit = "cm",
                isEditing = isEditing,
                step = 1f
            )
            
            InteractiveInputCard(
                icon = "⚖️",
                title = "Weight",
                value = weight,
                onValueChange = { weight = it },
                unit = "kg",
                isEditing = isEditing,
                step = 0.5f
            )
            
            InteractiveInputCard(
                icon = "😴",
                title = "Sleep Goal",
                value = sleep,
                onValueChange = { sleep = it },
                unit = "hrs",
                isEditing = isEditing,
                step = 1f
            )

            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Text(
                text = "Weight Progress",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            WeightGraph(
                dataPoints = listOf(UserData.weight + 2f, UserData.weight + 1.5f, UserData.weight + 0.5f, UserData.weight),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            )
        }
    }
}

@Composable
fun ProfileHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(80.dp),
            shape = CircleShape,
            color = PrimaryGreen
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = UserData.name.firstOrNull()?.toString() ?: "U",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(UserData.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Goal: ${UserData.calorieGoal} kcal", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }
    }
}

@Composable
fun InteractiveInputCard(
    icon: String,
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    unit: String,
    isEditing: Boolean,
    step: Float
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = icon, fontSize = 24.sp)
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                
                // Value Display
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = if (value % 1.0 == 0.0) value.toInt().toString() else String.format("%.1f", value),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isEditing) PrimaryGreen else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
            
            // Interactive Controls (+/-)
            AnimatedVisibility(
                visible = isEditing,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledIconButton(
                        onClick = { onValueChange(value - step) },
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Text("-", fontSize = 24.sp, fontWeight = FontWeight.Bold) // Used Text instead of Icon to solve missing Remove icon
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    FilledIconButton(
                        onClick = { onValueChange(value + step) },
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = PrimaryGreen)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                }
            }
        }
    }
}

@Composable
fun WeightGraph(dataPoints: List<Float>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        if (dataPoints.isEmpty()) return@Canvas

        val width = size.width
        val height = size.height
        val maxVal = dataPoints.maxOrNull() ?: 100f
        val minVal = dataPoints.minOrNull() ?: 0f
        val range = maxVal - minVal + 5 // Add padding

        val path = Path()
        val stepX = width / (dataPoints.size - 1)

        dataPoints.forEachIndexed { index, value ->
            val x = index * stepX
            val normalizedY = (value - minVal) / range
            val y = height - (normalizedY * height)

            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
            
            // Draw Point
            drawCircle(
                color = PrimaryGreen,
                radius = 8f,
                center = Offset(x, y)
            )
        }

        drawPath(
            path = path,
            color = PrimaryGreen,
            style = Stroke(width = 5f)
        )
    }
}
