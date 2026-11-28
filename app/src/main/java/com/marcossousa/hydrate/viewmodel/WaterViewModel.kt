package com.marcossousa.hydrate.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marcossousa.hydrate.data.WaterIntake
import com.marcossousa.hydrate.data.WaterRepository
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch

class WaterViewModel(private val repository: WaterRepository) : ViewModel() {
    private val dailyGoal = MutableStateFlow(2_000)
    private val currentZone = MutableStateFlow(ZoneId.systemDefault())
    private val currentDate = MutableStateFlow(LocalDate.now())
    private val _uiState = MutableStateFlow(WaterUiState())
    val uiState = _uiState.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _isSaving = MutableStateFlow(false)
    val isSaving = _isSaving.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                dailyGoal.value = repository.loadDailyGoal()
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                _error.value = "Não foi possível carregar a meta salva."
            }
            combine(
                repository.intakes.retryWhen { cause, _ ->
                    if (cause is CancellationException) throw cause
                    _error.value = "Não foi possível carregar os registros. Tentando novamente…"
                    delay(3_000)
                    true
                }, dailyGoal, currentDate, currentZone
            ) { intakes, goal, date, zone ->
                buildWaterUiState(intakes, goal, date, zone)
            }.collect { _uiState.value = it }
        }
    }

    fun refreshCurrentDate() {
        currentZone.value = ZoneId.systemDefault()
        currentDate.value = LocalDate.now(currentZone.value)
    }

    fun addIntake(amountMl: Int) {
        if (amountMl !in 1..MAX_INTAKE_ML || _isSaving.value || _uiState.value.isLoading) return
        _isSaving.value = true
        viewModelScope.launch {
            try {
                refreshCurrentDate()
                repository.addIntake(amountMl)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                _error.value = "Não foi possível salvar o consumo. Tente novamente."
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updateDailyGoal(amountMl: Int) {
        if (amountMl !in 1..MAX_DAILY_GOAL_ML || _isSaving.value || _uiState.value.isLoading) return
        _isSaving.value = true
        viewModelScope.launch {
            try {
                if (repository.saveDailyGoal(amountMl)) {
                    dailyGoal.value = amountMl
                } else {
                    _error.value = "Não foi possível salvar a meta. Tente novamente."
                }
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                _error.value = "Não foi possível salvar a meta. Tente novamente."
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updateIntake(intake: WaterIntake, amountMl: Int) {
        if (amountMl !in 1..MAX_INTAKE_ML || _isSaving.value || _uiState.value.isLoading) return
        _isSaving.value = true
        viewModelScope.launch {
            try {
                refreshCurrentDate()
                repository.updateIntake(intake, amountMl)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                _error.value = "Não foi possível atualizar o registro. Tente novamente."
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteIntake(intake: WaterIntake) {
        if (_isSaving.value) return
        _isSaving.value = true
        viewModelScope.launch {
            try {
                refreshCurrentDate()
                repository.deleteIntake(intake)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                _error.value = "Não foi possível excluir o registro. Tente novamente."
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
