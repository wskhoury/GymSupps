package com.gymsupps.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gymsupps.app.GymSuppsApplication
import com.gymsupps.app.data.entities.Exercise
import com.gymsupps.app.data.entities.ExerciseSet
import com.gymsupps.app.data.entities.WorkoutDay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class DayDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as GymSuppsApplication).repository

    private val _date = MutableStateFlow<String?>(null)

    val workoutDay: StateFlow<WorkoutDay?> = _date
        .filterNotNull()
        .flatMapLatest { repository.getWorkoutDay(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val exercises: StateFlow<List<Exercise>> = _date
        .filterNotNull()
        .flatMapLatest { repository.getExercisesForDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val oneRepMaxes: StateFlow<Map<String, Float>> = repository.getAllOneRepMaxes()
        .map { list -> list.associate { it.exerciseName to it.weight } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val customGroups = repository.getCustomMuscleGroups()
        .map { it.map { g -> g.name } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val muscleGroups: StateFlow<List<String>> = customGroups
        .map { custom -> (repository.predefinedMuscleGroups + custom).distinct() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.predefinedMuscleGroups)

    fun loadDay(date: String) {
        _date.value = date
        // Ensure a WorkoutDay row exists so we can attach exercises
        viewModelScope.launch {
            val existing = repository.getWorkoutDay(date).first()
            if (existing == null) {
                repository.saveWorkoutDay(WorkoutDay(date = date))
            }
        }
    }

    fun setMuscleGroup(group: String) {
        val date = _date.value ?: return
        viewModelScope.launch {
            val current = repository.getWorkoutDay(date).first()
            repository.saveWorkoutDay(
                (current ?: WorkoutDay(date = date)).copy(primaryMuscleGroup = group)
            )
        }
    }

    fun updateNotes(notes: String) {
        val date = _date.value ?: return
        viewModelScope.launch {
            val current = repository.getWorkoutDay(date).first()
            repository.saveWorkoutDay(
                (current ?: WorkoutDay(date = date)).copy(notes = notes)
            )
        }
    }

    fun addCustomMuscleGroup(name: String) {
        viewModelScope.launch {
            repository.addCustomMuscleGroup(name)
        }
    }

    fun addExercise(name: String) {
        val date = _date.value ?: return
        viewModelScope.launch {
            val currentExercises = repository.getExercisesForDate(date).first()
            repository.addExercise(date, name, orderIndex = currentExercises.size)
        }
    }

    fun deleteExercise(exercise: Exercise) {
        viewModelScope.launch {
            repository.deleteExercise(exercise)
        }
    }

    fun getSets(exerciseId: Long): Flow<List<ExerciseSet>> =
        repository.getSetsForExercise(exerciseId)

    fun addSet(exerciseId: Long, weight: Float, reps: Int) {
        viewModelScope.launch {
            val currentSets = repository.getSetsForExercise(exerciseId).first()
            val nextNumber = (currentSets.maxOfOrNull { it.setNumber } ?: 0) + 1
            repository.addSet(exerciseId, nextNumber, weight, reps)
        }
    }

    fun updateSet(set: ExerciseSet) {
        viewModelScope.launch {
            repository.updateSet(set)
        }
    }

    fun deleteSet(set: ExerciseSet) {
        viewModelScope.launch {
            repository.deleteSet(set)
        }
    }

    fun saveOneRepMax(exerciseName: String, weight: Float) {
        viewModelScope.launch {
            repository.saveOneRepMax(exerciseName, weight)
        }
    }
}
