package com.gymsupps.app.data.repository

import com.gymsupps.app.data.AppDatabase
import com.gymsupps.app.data.entities.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class GymRepository(private val db: AppDatabase) {

    private val workoutDao = db.workoutDao()
    private val oneRepMaxDao = db.oneRepMaxDao()
    private val muscleGroupDao = db.customMuscleGroupDao()
    private val supplementDao = db.supplementDao()

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun formatDate(date: LocalDate): String = date.format(dateFormatter)
    fun parseDate(dateStr: String): LocalDate = LocalDate.parse(dateStr, dateFormatter)

    // ---------- Workout Days ----------
    fun getWorkoutDay(date: String) = workoutDao.getWorkoutDay(date)
    fun getWorkoutDaysInRange(start: String, end: String) = workoutDao.getWorkoutDaysInRange(start, end)
    fun getAllWorkoutDates() = workoutDao.getAllWorkoutDates()

    suspend fun saveWorkoutDay(day: WorkoutDay) = workoutDao.upsertWorkoutDay(day)

    // ---------- Exercises & Sets ----------
    fun getExercisesForDate(date: String) = workoutDao.getExercisesForDate(date)

    suspend fun addExercise(date: String, name: String, orderIndex: Int = 0): Long {
        return workoutDao.insertExercise(
            Exercise(date = date, name = name, orderIndex = orderIndex)
        )
    }

    suspend fun updateExercise(exercise: Exercise) = workoutDao.updateExercise(exercise)
    suspend fun deleteExercise(exercise: Exercise) {
        workoutDao.deleteSetsForExercise(exercise.id)
        workoutDao.deleteExercise(exercise)
    }

    fun getSetsForExercise(exerciseId: Long) = workoutDao.getSetsForExercise(exerciseId)

    suspend fun addSet(exerciseId: Long, setNumber: Int, weight: Float, reps: Int): Long {
        return workoutDao.insertSet(
            ExerciseSet(
                exerciseId = exerciseId,
                setNumber = setNumber,
                weight = weight,
                reps = reps
            )
        )
    }

    suspend fun updateSet(set: ExerciseSet) = workoutDao.updateSet(set)
    suspend fun deleteSet(set: ExerciseSet) = workoutDao.deleteSet(set)

    // ---------- 1RM ----------
    fun getAllOneRepMaxes() = oneRepMaxDao.getAll()
    fun getOneRepMax(name: String) = oneRepMaxDao.getByName(name)

    suspend fun saveOneRepMax(exerciseName: String, weight: Float) {
        oneRepMaxDao.upsert(OneRepMax(exerciseName = exerciseName, weight = weight))
    }

    // ---------- Custom Muscle Groups ----------
    fun getCustomMuscleGroups() = muscleGroupDao.getAll()
    suspend fun addCustomMuscleGroup(name: String) = muscleGroupDao.insert(CustomMuscleGroup(name))
    suspend fun deleteCustomMuscleGroup(group: CustomMuscleGroup) = muscleGroupDao.delete(group)

    // Predefined + custom
    val predefinedMuscleGroups = listOf(
        "Chest", "Back", "Legs", "Shoulders", "Arms", "Core",
        "Cardio", "Swimming", "Full Body", "Rest"
    )

    // ---------- Supplements ----------
    fun getAllSupplements() = supplementDao.getAll()
    suspend fun getSupplement(id: Long) = supplementDao.getById(id)
    suspend fun saveSupplement(supplement: Supplement): Long = supplementDao.insert(supplement)
    suspend fun updateSupplement(supplement: Supplement) = supplementDao.update(supplement)
    suspend fun deleteSupplement(supplement: Supplement) = supplementDao.delete(supplement)

    fun getSupplementLogsForDate(date: String) = supplementDao.getLogsForDate(date)
    suspend fun setSupplementTaken(supplementId: Long, date: String, taken: Boolean) {
        supplementDao.upsertLog(
            SupplementLog(
                supplementId = supplementId,
                date = date,
                taken = taken,
                takenAt = if (taken) System.currentTimeMillis() else null
            )
        )
    }
}
