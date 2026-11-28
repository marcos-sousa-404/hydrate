package com.marcossousa.hydrate.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.marcossousa.hydrate.data.WaterIntake
import com.marcossousa.hydrate.ui.components.WaterAmountDialog
import com.marcossousa.hydrate.viewmodel.WaterUiState
import com.marcossousa.hydrate.viewmodel.MAX_INTAKE_ML
import java.text.NumberFormat
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HistoryScreen(
    state: WaterUiState,
    isSaving: Boolean,
    onDeleteIntake: (WaterIntake) -> Unit,
    onEditIntake: (WaterIntake, Int) -> Unit
) {
    var pendingDeleteId by rememberSaveable { mutableStateOf<Int?>(null) }
    var pendingEditId by rememberSaveable { mutableStateOf<Int?>(null) }
    val pendingIntake = state.days.flatMap { it.intakes }.firstOrNull { it.id == pendingDeleteId }
    val editingIntake = state.days.flatMap { it.intakes }.firstOrNull { it.id == pendingEditId }
    val locale = Locale.forLanguageTag("pt-BR")
    val numberFormat = NumberFormat.getIntegerInstance(locale)
    val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy", locale)
    val timeFormat = DateTimeFormatter.ofPattern("HH:mm", locale)

    if (state.days.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Seu histórico começa aqui", style = MaterialTheme.typography.titleLarge)
                Text("Registre seu primeiro consumo na tela Início.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            state.days.forEach { day ->
                val dateLabel = when (day.date) {
                    state.today -> "Hoje"
                    state.today.minusDays(1) -> "Ontem"
                    else -> day.date.format(dateFormat)
                }
                item(key = "day-${day.date}", contentType = "day") {
                    Column(Modifier.padding(top = 8.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(dateLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Total do dia: ${numberFormat.format(day.totalMl)} ml", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(day.intakes, key = { it.id }, contentType = { "intake" }) { intake ->
                    val time = Instant.ofEpochMilli(intake.timestamp).atZone(state.zone).format(timeFormat)
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${numberFormat.format(intake.amountMl)} ml", style = MaterialTheme.typography.titleMedium)
                                Text(time, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                TextButton(
                                    onClick = { pendingEditId = intake.id },
                                    enabled = !isSaving,
                                    modifier = Modifier.semantics { contentDescription = "Editar registro de ${intake.amountMl} ml às $time" }
                                ) { Text("Editar") }
                                TextButton(
                                    onClick = { pendingDeleteId = intake.id },
                                    enabled = !isSaving,
                                    modifier = Modifier.semantics { contentDescription = "Excluir registro de ${intake.amountMl} ml às $time" }
                                ) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingIntake != null) {
        WaterAmountDialog(
            title = "Editar consumo",
            confirmLabel = "Salvar",
            maxAmountMl = MAX_INTAKE_ML,
            initialValue = editingIntake.amountMl.toString(),
            onDismiss = { pendingEditId = null },
            onConfirm = { amountMl ->
                onEditIntake(editingIntake, amountMl)
                pendingEditId = null
            }
        )
    }

    if (pendingIntake != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text("Excluir registro?") },
            text = { Text("O consumo de ${numberFormat.format(pendingIntake.amountMl)} ml será removido do histórico.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteIntake(pendingIntake)
                    pendingDeleteId = null
                }, enabled = !isSaving) { Text("Excluir") }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteId = null }) { Text("Cancelar") } }
        )
    }
}
