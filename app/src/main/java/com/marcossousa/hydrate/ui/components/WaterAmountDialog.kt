package com.marcossousa.hydrate.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.marcossousa.hydrate.viewmodel.parseWaterAmount
import java.text.NumberFormat
import java.util.Locale

@Composable
fun WaterAmountDialog(
    title: String,
    confirmLabel: String,
    maxAmountMl: Int,
    initialValue: String = "",
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var amountText by rememberSaveable { mutableStateOf(initialValue) }
    var showError by rememberSaveable { mutableStateOf(false) }
    val maxAmountText = NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR")).format(maxAmountMl)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    showError = false
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Quantidade em ml") },
                suffix = { Text("ml") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = showError,
                supportingText = {
                    Text(
                        if (showError) "Informe de 1 a $maxAmountText ml, sem casas decimais."
                        else "De 1 a $maxAmountText ml."
                    )
                }
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = parseWaterAmount(amountText, maxAmountMl)
                if (amount == null) showError = true else onConfirm(amount)
            }) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
