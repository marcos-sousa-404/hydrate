package com.marcossousa.hydrate.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterIntakeDao {
    @Query("SELECT * FROM water_intakes ORDER BY timestamp DESC, id DESC")
    fun observeAll(): Flow<List<WaterIntake>>

    @Insert
    suspend fun insert(intake: WaterIntake)

    @Update
    suspend fun update(intake: WaterIntake)

    @Delete
    suspend fun delete(intake: WaterIntake)
}
