package com.ritual.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Habit::class, HabitLog::class],
    version = 1,
    exportSchema = false
)
abstract class RitualDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao

    companion object {
        @Volatile
        private var INSTANCE: RitualDatabase? = null

        fun getInstance(context: Context): RitualDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RitualDatabase::class.java,
                    "ritual_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
