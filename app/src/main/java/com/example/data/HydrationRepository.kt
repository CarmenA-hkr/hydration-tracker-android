package com.example.data

import kotlinx.coroutines.flow.Flow

class HydrationRepository(private val hydrationDao: HydrationDao) {
    val allIntakes: Flow<List<HydrationIntake>> = hydrationDao.getAllIntakes()

    suspend fun insertIntake(intake: HydrationIntake) {
        hydrationDao.insertIntake(intake)
    }

    suspend fun deleteIntake(intake: HydrationIntake) {
        hydrationDao.deleteIntake(intake)
    }

    suspend fun clearAllIntakes() {
        hydrationDao.clearAllIntakes()
    }
}
