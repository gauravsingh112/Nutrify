package com.example.myapplication.ui.screens.profile

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.UserData
import com.example.myapplication.ui.theme.PrimaryGreen

enum class ProfileStep {
    NAME, WEIGHT, HEIGHT
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ProfileCreationScreen(onFinish: () -> Unit) {
    var step by remember { mutableStateOf(ProfileStep.NAME) }
    var name by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf(70f) }
    var height by remember { mutableStateOf(170f) }

    // Update global user data on finish
    fun saveAndFinish() {
        UserData.name = name
        UserData.weight = weight
        UserData.height = height
        UserData.calculateGoals()
        onFinish()
    }

    Scaffold(
        topBar = {
            LinearProgressIndicator(
                progress = when (step) {
                    ProfileStep.NAME -> 0.33f
                    ProfileStep.WEIGHT -> 0.66f
                    ProfileStep.HEIGHT -> 1f
                },
                modifier = Modifier.fillMaxWidth(),
                color = PrimaryGreen,
                trackColor = Color.LightGray.copy(alpha = 0.2f)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    slideInHorizontally { width -> width } + fadeIn() with
                            slideOutHorizontally { width -> -width } + fadeOut()
                },
                label = "wizard"
            ) { targetStep ->
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    when (targetStep) {
                        ProfileStep.NAME -> {
                            WizardNameStep(
                                title = "How should we call you?",
                                value = name,
                                onValueChange = { name = it },
                                placeholder = "Your Name"
                            )
                        }
                        ProfileStep.WEIGHT -> {
                            // Modern Wheel-like Slider for Weight
                            WizardScaleStep(
                                title = "What is your weight?",
                                value = weight,
                                onValueChange = { weight = it },
                                range = 30f..150f,
                                unit = "kg"
                            )
                        }
                        ProfileStep.HEIGHT -> {
                            // Modern Slider for Height
                            WizardScaleStep(
                                title = "How tall are you?",
                                value = height,
                                onValueChange = { height = it },
                                range = 100f..250f,
                                unit = "cm"
                            )
                        }
                    }
                }
            }

            // Next/Finish FAB
            FloatingActionButton(
                onClick = {
                    when (step) {
                        ProfileStep.NAME -> if (name.isNotBlank()) step = ProfileStep.WEIGHT
                        ProfileStep.WEIGHT -> step = ProfileStep.HEIGHT
                        ProfileStep.HEIGHT -> saveAndFinish()
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 32.dp),
                containerColor = PrimaryGreen,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = if (step == ProfileStep.HEIGHT) Icons.Default.Check else Icons.Default.ArrowForward,
                    contentDescription = "Next",
                    tint = Color.White
                )
            }
            
            // Back button
            if (step != ProfileStep.NAME) {
                TextButton(
                    onClick = {
                        step = when (step) {
                            ProfileStep.HEIGHT -> ProfileStep.WEIGHT
                            ProfileStep.WEIGHT -> ProfileStep.NAME
                            else -> step
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 32.dp)
                ) {
                    Text("Back", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun WizardNameStep(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(48.dp))
        
        // Clean underlined input
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = MaterialTheme.typography.displayMedium.copy(
                fontWeight = FontWeight.Bold, 
                textAlign = TextAlign.Center,
                color = PrimaryGreen
            ),
            placeholder = { 
                Text(
                    placeholder, 
                    style = MaterialTheme.typography.displayMedium.copy(color = Color.LightGray),
                    textAlign = TextAlign.Center
                ) 
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
        
        Box(
            modifier = Modifier
                .width(150.dp)
                .height(4.dp)
                .background(PrimaryGreen, CircleShape)
        )
    }
}

@Composable
fun WizardScaleStep(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    range: ClosedFloatingPointRange<Float>,
    unit: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 24.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(48.dp))
        
        // Value Display with Circle Background
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .background(PrimaryGreen.copy(alpha = 0.1f), CircleShape)
            )
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = value.toInt().toString(),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryGreen,
                    fontSize = 80.sp
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.Gray
                )
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Modern Slider
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = PrimaryGreen,
                activeTrackColor = PrimaryGreen,
                inactiveTrackColor = PrimaryGreen.copy(alpha = 0.2f)
            ),
            modifier = Modifier.fillMaxWidth()
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(range.start.toInt().toString(), color = Color.Gray)
            Text(range.endInclusive.toInt().toString(), color = Color.Gray)
        }
    }
}
