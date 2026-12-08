package com.ritual.app.data

import androidx.room.withTransaction
import com.ritual.app.domain.PlantStageLogic
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneId

class HabitRepository(
    private val database: RitualDatabase,
    private val habitDao: HabitDao
) {
    fun observeHabits(): Flow<List<Habit>> = habitDao.observeAllHabits()

    fun observeCompletedLogs(): Flow<List<HabitLog>> = habitDao.observeAllCompletedLogs()

    suspend fun addHabit(name: String, emoji: String): Long {
        val trimmedName = name.trim()
        val habit = Habit(
            name = trimmedName,
            emoji = emoji,
            createdAt = System.currentTimeMillis(),
            currentStage = 1,
            lastCompletedDate = null,
            streakCount = 0
        )
        return habitDao.insertHabit(habit)
    }

    suspend fun completeHabitToday(habitId: Long, today: LocalDate = LocalDate.now()) {
        database.withTransaction {
            val habit = habitDao.getHabitById(habitId) ?: return@withTransaction
            if (habit.lastCompletedDate == today.toString()) {
                return@withTransaction
            }
            val updated = PlantStageLogic.completeHabit(habit, today)
            habitDao.updateHabit(updated)
            habitDao.insertLog(
                HabitLog(
                    habitId = habit.id,
                    date = today.toString(),
                    completed = true
                )
            )
        }
    }

    suspend fun evaluateMissedDays(
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ) {
        database.withTransaction {
            val habits = habitDao.getAllHabitsOnce()
            for (habit in habits) {
                val existingDates = habitDao.getAllLogDatesForHabit(habit.id).toSet()
                val evaluation = PlantStageLogic.evaluateMissedDays(
                    habit = habit,
                    today = today,
                    existingLogDates = existingDates,
                    zoneId = zoneId
                )
                if (evaluation.missedLogs.isNotEmpty()) {
                    habitDao.insertLogs(evaluation.missedLogs)
                    habitDao.updateHabit(evaluation.updatedHabit)
                }
            }
        }
    }

    suspend fun deleteHabit(habitId: Long) {
        habitDao.deleteHabitById(habitId)
    }
}
