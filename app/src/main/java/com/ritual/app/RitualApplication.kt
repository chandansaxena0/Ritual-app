package com.ritual.app

import android.app.Application
import com.ritual.app.data.HabitRepository
import com.ritual.app.data.RitualDatabase

class RitualApplication : Application() {

    val database: RitualDatabase by lazy {
        RitualDatabase.getInstance(this)
    }

    val repository: HabitRepository by lazy {
        HabitRepository(
            database = database,
            habitDao = database.habitDao()
        )
    }
}
