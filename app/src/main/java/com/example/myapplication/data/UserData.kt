package com.example.myapplication.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object UserData {
    var name by mutableStateOf("Guest")
    var weight by mutableStateOf(70f) // kg
    var height by mutableStateOf(170f) // cm
    var calorieGoal by mutableStateOf(2000)
    var sleepGoal by mutableStateOf(8)
    
    // Computed BMR-based goal (Simplified Mifflin-St Jeor)
    fun calculateGoals() {
        // Mock calculation for male
        val bmr = 10 * weight + 6.25 * height - 5 * 25 + 5
        calorieGoal = (bmr * 1.2).toInt() // Sedentary
    }
}
