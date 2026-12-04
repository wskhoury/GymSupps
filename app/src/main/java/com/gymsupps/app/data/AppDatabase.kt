package com.gymsupps.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.gymsupps.app.data.dao.*
import com.gymsupps.app.data.entities.*

@Database(
    entities = [
        WorkoutDay::class,
        Exercise::class,
        ExerciseSet::class,
        OneRepMax::class,
        CustomMuscleGroup::class,
        Supplement::class,
        SupplementLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
    abstract fun oneRepMaxDao(): OneRepMaxDao
    abstract fun customMuscleGroupDao(): CustomMuscleGroupDao
    abstract fun supplementDao(): SupplementDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gym_supps_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
