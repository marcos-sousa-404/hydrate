package com.marcossousa.hydrate.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.marcossousa.hydrate.ui.components.WaterAmountDialog
import com.marcossousa.hydrate.ui.components.WaterProgress
import com.marcossousa.hydrate.viewmodel.WaterUiState
import com.marcossousa.hydrate.viewmodel.MAX_INTAKE_ML
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(state: WaterUiState, isSaving: Boolean, onAddIntake: (Int) -> Unit) {
    var showCustomAmount by rememberSaveable { mutableStateOf(false) }
    val numberFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR")).apply {
        maximumFractionDigits = 1
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("Sua hidratação hoje", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WaterProgress(state.totalTodayMl, state.progress)
                Text("Meta diária: ${numberFormat.format(state.dailyGoalMl)} ml", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "${numberFormat.format(state.percentage)}% da meta",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    if (state.remainingMl == 0L) "Meta diária atingida!" else "Faltam ${numberFormat.format(state.remainingMl)} ml",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Registrar consumo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(150, 250, 500).forEach { amount ->
                    Button(onClick = { onAddIntake(amount) }, enabled = !isSaving) {
                        Text("+$amount ml")
                    }
                }
            }
            OutlinedButton(
                onClick = { showCustomAmount = true },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Quantidade personalizada") }
        }
    }

    if (showCustomAmount) {
        WaterAmountDialog(
            title = "Registrar consumo",
            confirmLabel = "Registrar",
            maxAmountMl = MAX_INTAKE_ML,
            onDismiss = { showCustomAmount = false },
            onConfirm = {
                onAddIntake(it)
                showCustomAmount = false
            }
        )
    }
}
