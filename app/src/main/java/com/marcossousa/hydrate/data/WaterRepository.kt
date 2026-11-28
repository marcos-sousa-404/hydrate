package com.marcossousa.hydrate.data

import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WaterRepository(
    private val dao: WaterIntakeDao,
    private val preferences: SharedPreferences
) {
    val intakes = dao.observeAll()

    suspend fun loadDailyGoal(): Int = withContext(Dispatchers.IO) {
        preferences.getInt("daily_goal_ml", 2_000).takeIf { it > 0 } ?: 2_000
    }

    suspend fun saveDailyGoal(amountMl: Int): Boolean = withContext(Dispatchers.IO) {
        preferences.edit().putInt("daily_goal_ml", amountMl).commit()
    }

    suspend fun addIntake(amountMl: Int) {
        dao.insert(WaterIntake(amountMl = amountMl, timestamp = System.currentTimeMillis()))
    }

    suspend fun deleteIntake(intake: WaterIntake) {
        dao.delete(intake)
    }

    suspend fun updateIntake(intake: WaterIntake, amountMl: Int) {
        dao.update(intake.copy(amountMl = amountMl))
    }
}
