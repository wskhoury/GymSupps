package com.gymsupps.app.ui.screens.daydetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymsupps.app.data.entities.Exercise
import com.gymsupps.app.data.entities.ExerciseSet
import com.gymsupps.app.ui.viewmodel.DayDetailViewModel
import com.gymsupps.app.util.DateUtils
import java.time.LocalDate
import androidx.compose.runtime.saveable.rememberSaveable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailScreen(
    date: String,
    onBack: () -> Unit,
    viewModel: DayDetailViewModel = viewModel()
) {
    LaunchedEffect(date) {
        viewModel.loadDay(date)
    }

    val workoutDay by viewModel.workoutDay.collectAsState()
    val exercises by viewModel.exercises.collectAsState()
    val oneRepMaxes by viewModel.oneRepMaxes.collectAsState()
    val muscleGroups by viewModel.muscleGroups.collectAsState()

    var showMusclePicker by remember { mutableStateOf(false) }
    var showAddExercise by remember { mutableStateOf(false) }

    val localDate = remember(date) { DateUtils.fromIso(date) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(DateUtils.formatDisplay(localDate)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showMusclePicker = true }) {
                        Icon(Icons.Default.FitnessCenter, contentDescription = "Muscle group")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddExercise = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add exercise")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))

                // Muscle group chip
                val muscle = workoutDay?.primaryMuscleGroup?.ifBlank { "Not set" } ?: "Not set"
                AssistChip(
                    onClick = { showMusclePicker = true },
                    label = { Text(muscle) },
                    leadingIcon = {
                        Icon(Icons.Default.FitnessCenter, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                )

                // Notes
                var notes by remember(workoutDay) { mutableStateOf(workoutDay?.notes ?: "") }
                OutlinedTextField(
                    value = notes,
                    onValueChange = {
                        notes = it
                        viewModel.updateNotes(it)
                    },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    maxLines = 3
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                Text(
                    "Exercises",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (exercises.isEmpty()) {
                item {
                    Text(
                        "No exercises yet. Tap + to add one.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }

            items(exercises, key = { it.id }) { exercise ->
            ExerciseCard(
                exercise = exercise,
                oneRepMax = oneRepMaxes[exercise.name],
                viewModel = viewModel
            )
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    // Muscle group picker dialog
    if (showMusclePicker) {
        MuscleGroupPickerDialog(
            current = workoutDay?.primaryMuscleGroup ?: "",
            groups = muscleGroups,
            onDismiss = { showMusclePicker = false },
            onSelect = {
                viewModel.setMuscleGroup(it)
                showMusclePicker = false
            },
            onAddCustom = { name ->
                viewModel.addCustomMuscleGroup(name)
            }
        )
    }

    // Add exercise dialog
    if (showAddExercise) {
        AddExerciseDialog(
            onDismiss = { showAddExercise = false },
            onConfirm = { name ->
                viewModel.addExercise(name)
                showAddExercise = false
            }
        )
    }
}

@Composable
private fun ExerciseCard(
    exercise: Exercise,
    oneRepMax: Float?,
    viewModel: DayDetailViewModel
) {
    var selectedPercentage by rememberSaveable(exercise.id) {
        mutableIntStateOf(80)
    }

    val sets by viewModel.getSets(exercise.id)
        .collectAsState(initial = emptyList())

    var showEdit1RM by remember {
        mutableStateOf(false)
    }

    var showAddSet by remember {
        mutableStateOf(false)
    }
    var showEdit1RM by remember { mutableStateOf(false) }
    var showAddSet by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = { viewModel.deleteExercise(exercise) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }

            // 1RM row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text(
                    "1RM: ${oneRepMax?.let { "%.0f lb".format(it) } ?: "Not set"}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = { showEdit1RM = true }) {
                    Text(if (oneRepMax == null) "Set 1RM" else "Edit")
                }
            }

            // Percentage selector
            if (oneRepMax != null) {
                val suggestedWeight = oneRepMax * selectedPercentage / 100f
            
                Text(
                    text = "Suggestion: $selectedPercentage% = ${suggestedWeight.toInt()} lb",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            
                Slider(
                    value = selectedPercentage.toFloat(),
                    onValueChange = { selectedPercentage = it.toInt() },
                    valueRange = 50f..95f,
                    steps = 8,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
                        

            // Sets
            sets.forEach { set ->
                SetRow(
                    set = set,
                    suggestedWeight = oneRepMax?.let { it * selectedPercentage / 100f },
                    onUpdate = { weight, reps ->
                        viewModel.updateSet(set.copy(weight = weight, reps = reps))
                    },
                    onDelete = { viewModel.deleteSet(set) }
                )
            }

            TextButton(
                onClick = { showAddSet = true },
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add set")
            }
        }
    }

    if (showEdit1RM) {
        Edit1RMDialog(
            current = oneRepMax,
            exerciseName = exercise.name,
            onDismiss = { showEdit1RM = false },
            onSave = { weight ->
                viewModel.saveOneRepMax(exercise.name, weight)
                showEdit1RM = false
            }
        )
    }

    if (showAddSet) {
        AddSetDialog(
            nextSetNumber = (sets.maxOfOrNull { it.setNumber } ?: 0) + 1,
            suggestedWeight = oneRepMax?.let { it * selectedPercentage / 100f },
            onDismiss = { showAddSet = false },
            onConfirm = { weight, reps ->
                viewModel.addSet(exercise.id, weight, reps)
                showAddSet = false
            }
        )
    }
}

@Composable
private fun SetRow(
    set: ExerciseSet,
    suggestedWeight: Float?,
    onUpdate: (Float, Int) -> Unit,
    onDelete: () -> Unit
) {
    var weightText by remember(set) { mutableStateOf(set.weight.toString()) }
    var repsText by remember(set) { mutableStateOf(set.reps.toString()) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Set ${set.setNumber}", modifier = Modifier.width(48.dp), style = MaterialTheme.typography.bodySmall)

        OutlinedTextField(
            value = weightText,
            onValueChange = {
                weightText = it
                it.toFloatOrNull()?.let { w -> onUpdate(w, repsText.toIntOrNull() ?: set.reps) }
            },
            label = { Text("lb") },
            modifier = Modifier.weight(1f),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            supportingText = {
                if (suggestedWeight != null) {
                    Text(
                        "sugg. %.0f".format(suggestedWeight),
                        color = Color.Gray,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        )

        Spacer(modifier = Modifier.width(8.dp))

        OutlinedTextField(
            value = repsText,
            onValueChange = {
                repsText = it
                it.toIntOrNull()?.let { r -> onUpdate(weightText.toFloatOrNull() ?: set.weight, r) }
            },
            label = { Text("reps") },
            modifier = Modifier.weight(0.8f),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Close, contentDescription = "Remove set", modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun MuscleGroupPickerDialog(
    current: String,
    groups: List<String>,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    onAddCustom: (String) -> Unit
) {
    var showCustom by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Muscle Group / Activity") },
        text = {
            if (showCustom) {
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    label = { Text("Custom name") },
                    singleLine = true
                )
            } else {
                Column {
                    groups.forEach { group ->
                        TextButton(
                            onClick = { onSelect(group) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                group,
                                fontWeight = if (group == current) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                    TextButton(onClick = { showCustom = true }) {
                        Text("+ Add custom")
                    }
                }
            }
        },
        confirmButton = {
            if (showCustom) {
                TextButton(
                    onClick = {
                        if (customName.isNotBlank()) {
                            onAddCustom(customName.trim())
                            onSelect(customName.trim())
                        }
                    }
                ) { Text("Add") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddExerciseDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Exercise") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Exercise name (e.g. Bench Press)") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onConfirm(name.trim()) },
                enabled = name.isNotBlank()
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun Edit1RMDialog(
    current: Float?,
    exerciseName: String,
    onDismiss: () -> Unit,
    onSave: (Float) -> Unit
) {
    var text by remember { mutableStateOf(current?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("1RM for $exerciseName") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Weight (lb)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    text.toFloatOrNull()?.let { onSave(it) }
                },
                enabled = text.toFloatOrNull() != null
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddSetDialog(
    nextSetNumber: Int,
    suggestedWeight: Float?,
    onDismiss: () -> Unit,
    onConfirm: (Float, Int) -> Unit
) {
    var weight by remember { mutableStateOf(suggestedWeight?.toString() ?: "") }
    var reps by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Set $nextSetNumber") },
        text = {
            Column {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight (lb)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it },
                    label = { Text("Reps") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                if (suggestedWeight != null) {
                    Text(
                        "Suggested: %.0f lb".format(suggestedWeight),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val w = weight.toFloatOrNull()
                    val r = reps.toIntOrNull()
                    if (w != null && r != null) onConfirm(w, r)
                },
                enabled = weight.toFloatOrNull() != null && reps.toIntOrNull() != null
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
