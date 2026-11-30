package com.francisco.splitbite.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.francisco.splitbite.model.DishCategory
import com.francisco.splitbite.model.DishRowUi
import com.francisco.splitbite.model.ParticipantChipUi
import com.francisco.splitbite.ui.theme.TerracottaPrimary
import kotlin.math.roundToLong

@Composable
fun AssignDishDialog(
    dish: DishRowUi,
    participants: List<ParticipantChipUi>,
    activeParticipantId: String,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    var selectedIds by remember(dish.id) { mutableStateOf(dish.assignedParticipantIds.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = dish.name, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(text = "Total: ${dish.totalPriceText} · ¿Quién lo compartió?")
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { selectedIds = setOf(activeParticipantId) }) {
                        Text("Solo yo", color = TerracottaPrimary)
                    }
                    TextButton(onClick = { selectedIds = participants.map { it.id }.toSet() }) {
                        Text("Todos", color = TerracottaPrimary)
                    }
                }
                participants.forEach { participant ->
                    val checked = participant.id in selectedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedIds = if (checked) {
                                    selectedIds - participant.id
                                } else {
                                    selectedIds + participant.id
                                }
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                selectedIds = if (isChecked) {
                                    selectedIds + participant.id
                                } else {
                                    selectedIds - participant.id
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        ParticipantAvatar(
                            initial = participant.initial,
                            colorIndex = participant.colorIndex,
                            size = 30.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = participant.rawName)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(selectedIds.toList()) }) {
                Text("Guardar", color = TerracottaPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun AddParticipantDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir comensal", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }) {
                Text("Añadir", color = TerracottaPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditTipDialog(
    currentTipPercentage: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var tipText by remember { mutableStateOf(currentTipPercentage.toString()) }
    val presets = listOf(0, 5, 10, 15, 20)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajustar propina", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = tipText.toIntOrNull() == preset,
                            onClick = { tipText = preset.toString() },
                            label = { Text("$preset%") }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = tipText,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() } && value.length <= 3) {
                            tipText = value
                        }
                    },
                    label = { Text("Porcentaje (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsed = tipText.toIntOrNull() ?: currentTipPercentage
                    onConfirm(parsed)
                }
            ) {
                Text("Aplicar", color = TerracottaPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun AddDishDialog(
    participants: List<ParticipantChipUi>,
    onDismiss: () -> Unit,
    onConfirm: (String, Long, DishCategory, List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf(participants.map { it.id }.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo plato o bebida", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del plato") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Precio (€), ej. 12,50") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Repartir entre:")
                participants.forEach { p ->
                    val checked = p.id in selectedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedIds = if (checked) selectedIds - p.id else selectedIds + p.id
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                selectedIds = if (isChecked) selectedIds + p.id else selectedIds - p.id
                            }
                        )
                        Text(text = p.rawName)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val normalized = priceText.trim().replace(',', '.')
                    val euros = normalized.toDoubleOrNull() ?: 0.0
                    val cents = (euros * 100.0).roundToLong()
                    onConfirm(name, cents, DishCategory.OTHER, selectedIds.toList())
                }
            ) {
                Text("Añadir", color = TerracottaPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
