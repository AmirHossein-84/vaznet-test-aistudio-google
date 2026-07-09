package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single user profile
    val gender: String, // "male", "female"
    val age: Int,
    val height: Double, // in cm
    val weight: Double, // in kg
    val activityLevel: String, // "sedentary", "light", "moderate", "active"
    val goal: String, // "lose", "maintain", "gain"
    val targetWeight: Double, // in kg
    val dailyCalorieTarget: Int
)

@Entity(tableName = "weight_logs")
data class WeightLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // "yyyy-MM-dd"
    val weight: Double // in kg
)

@Entity(tableName = "food_logs")
data class FoodLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // "yyyy-MM-dd"
    val mealType: String, // "breakfast", "lunch", "dinner", "snack"
    val foodName: String,
    val calories: Int,
    val portionSize: Double,
    val portionUnit: String
)

@Entity(tableName = "water_logs")
data class WaterLog(
    @PrimaryKey val date: String, // "yyyy-MM-dd"
    val glassesCount: Int
)

@Entity(tableName = "exercise_logs")
data class ExerciseLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // "yyyy-MM-dd"
    val exerciseName: String,
    val durationMinutes: Int,
    val burnedCalories: Int
)

data class PredefinedFood(
    val id: String,
    val namePersian: String,
    val nameEnglish: String,
    val calories: Int, // per unit
    val unitPersian: String,
    val defaultPortion: Double = 1.0
)

data class PredefinedExercise(
    val id: String,
    val namePersian: String,
    val burnedCaloriesPerMinute: Double
)
