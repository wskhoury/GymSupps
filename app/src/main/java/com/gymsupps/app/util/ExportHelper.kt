package com.gymsupps.app.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.gymsupps.app.data.entities.Exercise
import com.gymsupps.app.data.entities.ExerciseSet
import com.gymsupps.app.data.entities.WorkoutDay
import java.io.File
import java.io.FileWriter

/**
 * Simple CSV export (opens easily in Excel).
 * Later can be upgraded to real .xlsx with Apache POI if needed.
 */
object ExportHelper {

    fun exportWorkoutsToCsv(
        context: Context,
        days: List<WorkoutDay>,
        exercisesByDate: Map<String, List<Exercise>>,
        setsByExerciseId: Map<Long, List<ExerciseSet>>
    ): File {
        val file = File(context.cacheDir, "workout_export_${System.currentTimeMillis()}.csv")
        FileWriter(file).use { writer ->
            writer.appendLine("Date,Muscle Group,Notes,Exercise,Set,Weight (lb),Reps")

            days.sortedBy { it.date }.forEach { day ->
                val exercises = exercisesByDate[day.date] ?: emptyList()
                if (exercises.isEmpty()) {
                    writer.appendLine("${day.date},${day.primaryMuscleGroup},\"${day.notes}\",,,,")
                } else {
                    exercises.forEach { exercise ->
                        val sets = setsByExerciseId[exercise.id] ?: emptyList()
                        if (sets.isEmpty()) {
                            writer.appendLine(
                                "${day.date},${day.primaryMuscleGroup},\"${day.notes}\",${exercise.name},,,"
                            )
                        } else {
                            sets.forEach { set ->
                                writer.appendLine(
                                    "${day.date},${day.primaryMuscleGroup},\"${day.notes}\"," +
                                            "${exercise.name},${set.setNumber},${set.weight},${set.reps}"
                                )
                            }
                        }
                    }
                }
            }
        }
        return file
    }

    fun shareCsv(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export workouts"))
    }
}
