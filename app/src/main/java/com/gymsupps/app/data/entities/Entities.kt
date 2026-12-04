package com.gymsupps.app.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A workout session for a specific day.
 * One day can have one main session (we keep it simple).
 */
@Entity(tableName = "workout_days")
data class WorkoutDay(
    @PrimaryKey
    val date: String,                     // "YYYY-MM-DD"
    val primaryMuscleGroup: String = "",  // e.g. "Chest", "Legs", "Cardio", "Swimming", "Rest", or custom
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * An exercise performed on a specific day.
 */
@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutDay::class,
            parentColumns = ["date"],
            childColumns = ["date"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("date")]
)
data class Exercise(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,                     // links to WorkoutDay
    val name: String,                     // e.g. "Bench Press"
    val orderIndex: Int = 0
)

/**
 * Individual set for an exercise (weight + reps).
 */
@Entity(
    tableName = "exercise_sets",
    foreignKeys = [
        ForeignKey(
            entity = Exercise::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("exerciseId")]
)
data class ExerciseSet(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val exerciseId: Long,
    val setNumber: Int,                   // 1, 2, 3...
    val weight: Float,                    // in lb or kg (user preference later)
    val reps: Int,
    val note: String = ""
)

/**
 * Stores the current 1RM for an exercise name.
 * Keyed by exercise name so it persists across days.
 */
@Entity(tableName = "one_rep_maxes")
data class OneRepMax(
    @PrimaryKey
    val exerciseName: String,             // e.g. "Bench Press"
    val weight: Float,                    // current 1RM
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Custom muscle groups the user has added.
 */
@Entity(tableName = "custom_muscle_groups")
data class CustomMuscleGroup(
    @PrimaryKey
    val name: String
)

/**
 * Supplement definition (recurring).
 */
@Entity(tableName = "supplements")
data class Supplement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,                     // e.g. "Multivitamin"
    val hour: Int,                        // 0-23
    val minute: Int,                      // 0-59
    val enabled: Boolean = true,
    val notes: String = ""
)

/**
 * Tracks whether a supplement was taken on a specific day.
 */
@Entity(
    tableName = "supplement_logs",
    primaryKeys = ["supplementId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = Supplement::class,
            parentColumns = ["id"],
            childColumns = ["supplementId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class SupplementLog(
    val supplementId: Long,
    val date: String,                     // "YYYY-MM-DD"
    val taken: Boolean = false,
    val takenAt: Long? = null
)
