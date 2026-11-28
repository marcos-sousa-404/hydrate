package com.marcossousa.hydrate.viewmodel

import com.marcossousa.hydrate.data.WaterIntake
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

const val MAX_INTAKE_ML = 2_000
const val MAX_DAILY_GOAL_ML = 10_000

data class WaterDay(
    val date: LocalDate,
    val intakes: List<WaterIntake>
) {
    val totalMl: Long = intakes.sumOf { it.amountMl.toLong() }
}

data class WaterUiState(
    val dailyGoalMl: Int = 2_000,
    val today: LocalDate = LocalDate.now(),
    val zone: ZoneId = ZoneId.systemDefault(),
    val days: List<WaterDay> = emptyList(),
    val totalTodayMl: Long = 0,
    val isLoading: Boolean = true
) {
    val progress: Float get() = (totalTodayMl.toDouble() / dailyGoalMl).coerceIn(0.0, 1.0).toFloat()
    val percentage: Double get() = totalTodayMl.toDouble() / dailyGoalMl * 100
    val remainingMl: Long get() = (dailyGoalMl.toLong() - totalTodayMl).coerceAtLeast(0)
}

internal fun buildWaterUiState(
    intakes: List<WaterIntake>,
    dailyGoalMl: Int,
    today: LocalDate,
    zone: ZoneId
): WaterUiState {
    val days = intakes.groupBy {
        Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate()
    }.toSortedMap(compareByDescending { it }).map { (date, entries) ->
        WaterDay(date, entries.sortedWith(compareByDescending<WaterIntake> { it.timestamp }.thenByDescending { it.id }))
    }
    return WaterUiState(
        dailyGoalMl = dailyGoalMl,
        today = today,
        zone = zone,
        days = days,
        totalTodayMl = days.firstOrNull { it.date == today }?.totalMl ?: 0,
        isLoading = false
    )
}

internal fun parseWaterAmount(text: String, maxAmountMl: Int): Int? =
    text.trim().toIntOrNull()?.takeIf { it in 1..maxAmountMl }
