package com.example.data.repository

import com.example.data.dao.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val userProfileDao: UserProfileDao,
    private val weightLogDao: WeightLogDao,
    private val foodLogDao: FoodLogDao,
    private val waterLogDao: WaterLogDao,
    private val exerciseLogDao: ExerciseLogDao
) {
    val userProfile: Flow<UserProfile?> = userProfileDao.getUserProfile()
    val allWeightLogs: Flow<List<WeightLog>> = weightLogDao.getAllWeightLogs()

    suspend fun saveProfile(profile: UserProfile) {
        userProfileDao.insertProfile(profile)
    }

    suspend fun insertWeightLog(log: WeightLog) {
        weightLogDao.insertWeightLog(log)
    }

    suspend fun deleteWeightLog(id: Int) {
        weightLogDao.deleteWeightLog(id)
    }

    fun getFoodLogsByDate(date: String): Flow<List<FoodLog>> {
        return foodLogDao.getFoodLogsByDate(date)
    }

    suspend fun insertFoodLog(log: FoodLog) {
        foodLogDao.insertFoodLog(log)
    }

    suspend fun deleteFoodLog(id: Int) {
        foodLogDao.deleteFoodLog(id)
    }

    fun getWaterLogByDate(date: String): Flow<WaterLog?> {
        return waterLogDao.getWaterLogByDate(date)
    }

    suspend fun saveWaterLog(log: WaterLog) {
        waterLogDao.insertWaterLog(log)
    }

    fun getExerciseLogsByDate(date: String): Flow<List<ExerciseLog>> {
        return exerciseLogDao.getExerciseLogsByDate(date)
    }

    suspend fun insertExerciseLog(log: ExerciseLog) {
        exerciseLogDao.insertExerciseLog(log)
    }

    suspend fun deleteExerciseLog(id: Int) {
        exerciseLogDao.deleteExerciseLog(id)
    }
}
