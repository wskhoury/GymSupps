package com.gymsupps.app.data.dao

import androidx.room.*
import com.gymsupps.app.data.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Query("SELECT * FROM workout_days WHERE date = :date")
    fun getWorkoutDay(date: String): Flow<WorkoutDay?>

    @Query("SELECT * FROM workout_days WHERE date BETWEEN :start AND :end ORDER BY date")
    fun getWorkoutDaysInRange(start: String, end: String): Flow<List<WorkoutDay>>

    @Query("SELECT date FROM workout_days")
    fun getAllWorkoutDates(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkoutDay(day: WorkoutDay)

    @Delete
    suspend fun deleteWorkoutDay(day: WorkoutDay)

    // Exercises
    @Query("SELECT * FROM exercises WHERE date = :date ORDER BY orderIndex")
    fun getExercisesForDate(date: String): Flow<List<Exercise>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: Exercise): Long

    @Update
    suspend fun updateExercise(exercise: Exercise)

    @Delete
    suspend fun deleteExercise(exercise: Exercise)

    // Sets
    @Query("SELECT * FROM exercise_sets WHERE exerciseId = :exerciseId ORDER BY setNumber")
    fun getSetsForExercise(exerciseId: Long): Flow<List<ExerciseSet>>

    @Query("SELECT * FROM exercise_sets WHERE exerciseId IN (SELECT id FROM exercises WHERE date = :date)")
    fun getAllSetsForDate(date: String): Flow<List<ExerciseSet>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSet(set: ExerciseSet): Long

    @Update
    suspend fun updateSet(set: ExerciseSet)

    @Delete
    suspend fun deleteSet(set: ExerciseSet)

    @Query("DELETE FROM exercise_sets WHERE exerciseId = :exerciseId")
    suspend fun deleteSetsForExercise(exerciseId: Long)
}

@Dao
interface OneRepMaxDao {
    @Query("SELECT * FROM one_rep_maxes")
    fun getAll(): Flow<List<OneRepMax>>

    @Query("SELECT * FROM one_rep_maxes WHERE exerciseName = :name")
    fun getByName(name: String): Flow<OneRepMax?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(oneRepMax: OneRepMax)

    @Delete
    suspend fun delete(oneRepMax: OneRepMax)
}

@Dao
interface CustomMuscleGroupDao {
    @Query("SELECT * FROM custom_muscle_groups ORDER BY name")
    fun getAll(): Flow<List<CustomMuscleGroup>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(group: CustomMuscleGroup)

    @Delete
    suspend fun delete(group: CustomMuscleGroup)
}

@Dao
interface SupplementDao {
    @Query("SELECT * FROM supplements ORDER BY hour, minute")
    fun getAll(): Flow<List<Supplement>>

    @Query("SELECT * FROM supplements WHERE id = :id")
    suspend fun getById(id: Long): Supplement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(supplement: Supplement): Long

    @Update
    suspend fun update(supplement: Supplement)

    @Delete
    suspend fun delete(supplement: Supplement)

    // Logs
    @Query("SELECT * FROM supplement_logs WHERE date = :date")
    fun getLogsForDate(date: String): Flow<List<SupplementLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: SupplementLog)

    @Query("SELECT * FROM supplement_logs WHERE date BETWEEN :start AND :end")
    fun getLogsInRange(start: String, end: String): Flow<List<SupplementLog>>
}
