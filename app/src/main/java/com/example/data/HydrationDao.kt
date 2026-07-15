package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HydrationDao {
    @Query("SELECT * FROM hydration_intakes ORDER BY timestamp DESC")
    fun getAllIntakes(): Flow<List<HydrationIntake>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIntake(intake: HydrationIntake)

    @Delete
    suspend fun deleteIntake(intake: HydrationIntake)

    @Query("DELETE FROM hydration_intakes")
    suspend fun clearAllIntakes()
}
