package com.gymsupps.app.ui.screens.supplements

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymsupps.app.data.entities.Supplement
import com.gymsupps.app.ui.viewmodel.SupplementsViewModel
import com.gymsupps.app.util.DateUtils
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupplementsScreen(
    viewModel: SupplementsViewModel = viewModel()
) {
    val supplements by viewModel.supplements.collectAsState()
    val logs by viewModel.todayLogs.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingSupplement by remember { mutableStateOf<Supplement?>(null) }

    val today = DateUtils.toIso(LocalDate.now())

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Supplements") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add supplement")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Today's schedule",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Tap the checkbox when you take it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (supplements.isEmpty()) {
                item {
                    Text(
                        "No supplements yet. Tap + to add your first one (e.g. Multivitamin at 8:00).",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }

            items(supplements, key = { it.id }) { supplement ->
                val isTaken = logs[supplement.id] == true

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isTaken)
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                        else
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isTaken,
                            onCheckedChange = { taken ->
                                viewModel.setTaken(supplement.id, today, taken)
                            }
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                supplement.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "%02d:%02d".format(supplement.hour, supplement.minute),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (supplement.notes.isNotBlank()) {
                                Text(
                                    supplement.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(onClick = { editingSupplement = supplement }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { viewModel.deleteSupplement(supplement) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    if (showAddDialog) {
        SupplementDialog(
            title = "Add Supplement",
            onDismiss = { showAddDialog = false },
            onSave = { name, hour, minute, notes ->
                viewModel.addSupplement(name, hour, minute, notes)
                showAddDialog = false
            }
        )
    }

    editingSupplement?.let { supp ->
        SupplementDialog(
            title = "Edit Supplement",
            initialName = supp.name,
            initialHour = supp.hour,
            initialMinute = supp.minute,
            initialNotes = supp.notes,
            onDismiss = { editingSupplement = null },
            onSave = { name, hour, minute, notes ->
                viewModel.updateSupplement(
                    supp.copy(name = name, hour = hour, minute = minute, notes = notes)
                )
                editingSupplement = null
            }
        )
    }
}

@Composable
private fun SupplementDialog(
    title: String,
    initialName: String = "",
    initialHour: Int = 8,
    initialMinute: Int = 0,
    initialNotes: String = "",
    onDismiss: () -> Unit,
    onSave: (name: String, hour: Int, minute: Int, notes: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var hourText by remember { mutableStateOf(initialHour.toString()) }
    var minuteText by remember { mutableStateOf("%02d".format(initialMinute)) }
    var notes by remember { mutableStateOf(initialNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name (e.g. Multivitamin)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hourText,
                        onValueChange = { hourText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Hour (0-23)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = minuteText,
                        onValueChange = { minuteText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Minute") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val hour = hourText.toIntOrNull()
            val minute = minuteText.toIntOrNull()
            TextButton(
                onClick = {
                    if (name.isNotBlank() && hour != null && minute != null &&
                        hour in 0..23 && minute in 0..59
                    ) {
                        onSave(name.trim(), hour, minute, notes.trim())
                    }
                },
                enabled = name.isNotBlank() &&
                        hourText.toIntOrNull() in 0..23 &&
                        minuteText.toIntOrNull() in 0..59
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
