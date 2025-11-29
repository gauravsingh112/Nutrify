package com.example.myapplication.ui.screens.capture

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip // Added missing import
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.myapplication.ui.theme.PrimaryGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// OpenFoodFacts API Interface
interface OpenFoodFactsApi {
    @GET("cgi/search.pl")
    suspend fun searchProduct(
        @Query("search_terms") query: String,
        @Query("search_simple") simple: Int = 1,
        @Query("action") action: String = "process",
        @Query("json") json: Int = 1
    ): FoodResponse
}

data class FoodResponse(val products: List<Product>?)
data class Product(
    val product_name: String?,
    val image_url: String?, 
    val nutriments: Nutriments?
)
data class Nutriments(
    val energy_value: Float?, 
    @com.google.gson.annotations.SerializedName("energy-kcal_100g") val energy_kcal: Float?,
    @com.google.gson.annotations.SerializedName("proteins_100g") val proteins: Float?,
    @com.google.gson.annotations.SerializedName("carbohydrates_100g") val carbohydrates: Float?,
    @com.google.gson.annotations.SerializedName("fat_100g") val fat: Float?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaptureScreen(onClose: () -> Unit) {
    var showResult by remember { mutableStateOf(false) }
    var isScanning by remember { mutableStateOf(true) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var manualQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    
    var identifiedFoodName by remember { mutableStateOf("Loading...") }
    var identifiedFoodImage by remember { mutableStateOf<String?>(null) }
    var calories by remember { mutableStateOf(0) }
    var protein by remember { mutableStateOf(0f) }
    var carbs by remember { mutableStateOf(0f) }
    var fat by remember { mutableStateOf(0f) }

    // Initialize Retrofit
    val retrofit = remember {
        Retrofit.Builder()
            .baseUrl("https://world.openfoodfacts.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenFoodFactsApi::class.java)
    }

    fun searchFood(query: String) {
        if (query.isBlank()) return
        scope.launch {
            isScanning = false
            isAnalyzing = true
            
            try {
                identifiedFoodName = query
                identifiedFoodImage = null
                // Real API Call
                val response = retrofit.searchProduct(query)
                val product = response.products?.firstOrNull()
                
                if (product != null) {
                    identifiedFoodName = product.product_name ?: query
                    identifiedFoodImage = product.image_url
                    val nutriments = product.nutriments
                    calories = nutriments?.energy_kcal?.toInt() ?: 0
                    protein = nutriments?.proteins ?: 0f
                    carbs = nutriments?.carbohydrates ?: 0f
                    fat = nutriments?.fat ?: 0f
                } else {
                    identifiedFoodName = "Not found"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                identifiedFoodName = "Error"
            }
            
            isAnalyzing = false
            showResult = true
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        
        if (showResult) {
            AnalysisResultOverlay(
                foodName = identifiedFoodName,
                foodImage = identifiedFoodImage,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat,
                onClose = onClose
            )
        } else if (isAnalyzing) {
            AnalyzingAnimation()
        } else {
            // Mock Camera Preview Area
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 150.dp) 
                    .background(Color.DarkGray) 
            ) {
                 Text(
                    text = "Camera Preview Simulator",
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
                
                // Scanning Animation
                ScannerOverlay()
            }

            // Top Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
                IconButton(onClick = { /* Toggle Flash */ }) {
                    Icon(Icons.Default.Settings, contentDescription = "Flash", tint = Color.White)
                }
            }

            // Bottom Controls
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.8f))
                    .padding(bottom = 32.dp, top = 16.dp, start = 16.dp, end = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Manual Search Bar
                OutlinedTextField(
                    value = manualQuery,
                    onValueChange = { manualQuery = it },
                    placeholder = { Text("Search food (e.g. Samosa)...", color = Color.Gray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.1f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.1f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = Color.Gray
                    ),
                    trailingIcon = {
                        IconButton(onClick = { searchFood(manualQuery) }) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = PrimaryGreen)
                        }
                    },
                    keyboardActions = KeyboardActions(onSearch = { searchFood(manualQuery) }),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    singleLine = true
                )
                
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Gallery Upload Option
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { 
                        // Simulate finding "Paneer" from gallery to show Indian support
                        searchFood("Paneer")
                    }) {
                        Icon(Icons.Default.Home, contentDescription = "Gallery", tint = Color.White)
                        Text("Gallery", color = Color.White, fontSize = 12.sp)
                    }
                    
                    // Shutter Button
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .border(4.dp, Color.White, CircleShape)
                            .padding(4.dp)
                            .background(PrimaryGreen, CircleShape)
                            .clickable { 
                                // Simulate finding "Samosa" from camera
                                searchFood("Samosa")
                            }
                    )
                    
                    // Placeholder
                    Text("Auto", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun AnalyzingAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "analyzing")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.9f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        alpha = 0.5f
                    }
                    .background(PrimaryGreen, CircleShape)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "Analyzing...",
                color = PrimaryGreen,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Identifying Indian Food...", // Updated text
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// Helper for graphicsLayer - REMOVE THIS as it caused conflict, use standard Modifier.graphicsLayer
// fun Modifier.graphicsLayer... 

@Composable
fun AnalysisResultOverlay(
    foodName: String,
    foodImage: String?, // Added image parameter
    calories: Int,
    protein: Float,
    carbs: Float,
    fat: Float,
    onClose: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn()
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 50.dp),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .background(Color.Gray.copy(alpha = 0.3f), CircleShape)
                )
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Analysis Complete",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Display Food Image if available
                if (foodImage != null) {
                    AsyncImage(
                        model = foodImage,
                        contentDescription = foodName,
                        modifier = Modifier
                            .size(200.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.LightGray.copy(alpha = 0.3f)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    // Placeholder
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(PrimaryGreen.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🍎", fontSize = 60.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                // Identified Food
                Text("Identified: $foodName", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(32.dp))
                
                // Calorie Circle
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = 0.75f,
                        modifier = Modifier.size(150.dp),
                        color = PrimaryGreen,
                        strokeWidth = 12.dp
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(calories.toString(), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                        Text("kcal", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Macros
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MacroStat("Protein", "${String.format("%.1f", protein)}g", Color(0xFF90CAF9))
                    MacroStat("Carbs", "${String.format("%.1f", carbs)}g", Color(0xFFA5D6A7))
                    MacroStat("Fat", "${String.format("%.1f", fat)}g", Color(0xFFFFF59D))
                }
                
                Spacer(modifier = Modifier.height(48.dp))
                
                Button(
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Add to Log")
                }
            }
        }
    }
}

@Composable
fun MacroStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(12.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.height(8.dp))
        Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = Color.Gray, fontSize = 14.sp)
    }
}

@Composable
fun ScannerOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "scanner")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val lineY = size.height * scanLineY
        
        drawLine(
            color = PrimaryGreen,
            start = androidx.compose.ui.geometry.Offset(0f, lineY),
            end = androidx.compose.ui.geometry.Offset(size.width, lineY),
            strokeWidth = 4f
        )
        
        // Draw a focus rect
        val rectSize = 300.dp.toPx()
        val left = (size.width - rectSize) / 2
        val top = (size.height - rectSize) / 2
        
        drawRect(
            color = Color.White.copy(alpha = 0.5f),
            topLeft = androidx.compose.ui.geometry.Offset(left, top),
            size = androidx.compose.ui.geometry.Size(rectSize, rectSize),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}
