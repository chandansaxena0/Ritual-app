package com.ritual.app.domain

import com.ritual.app.data.Habit
import com.ritual.app.data.HabitLog
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

enum class PlantStage(
    val level: Int,
    val emoji: String,
    val title: String,
    val targetDay: Int
) {
    SEED(level = 1, emoji = "🌱", title = "Seed", targetDay = 1),
    SPROUT(level = 2, emoji = "🌿", title = "Leafing", targetDay = 3),
    POTTED(level = 3, emoji = "🪴", title = "Potted", targetDay = 5),
    TREE(level = 4, emoji = "🌳", title = "Blooming", targetDay = 7);

    companion object {
        fun fromLevel(level: Int): PlantStage {
            return entries.firstOrNull { it.level == level.coerceIn(1, 4) } ?: SEED
        }
    }
}

data class WiltEvaluationResult(
    val updatedHabit: Habit,
    val missedLogs: List<HabitLog>,
    val didWilt: Boolean
)

object PlantStageLogic {

    val PRESET_EMOJIS: List<String> = listOf(
        "💧", "📚", "🧘", "🏃", "✍️", "🥗",
        "💤", "🎸", "🧠", "☀️", "💻", "🎨"
    )

    fun stageFromStreak(streakCount: Int): Int {
        return when {
            streakCount >= 7 -> 4
            streakCount >= 5 -> 3
            streakCount >= 3 -> 2
            else -> 1
        }
    }

    fun computeStageAfterCompletion(currentStage: Int, newStreak: Int): Int {
        val clampedStage = currentStage.coerceIn(1, 4)
        val streakStage = stageFromStreak(newStreak)
        if (streakStage >= clampedStage) {
            return streakStage
        }
        // When recovering after wilting, every 2 consecutive days restores 1 plant stage.
        return if (newStreak >= 2 && newStreak % 2 == 0) {
            (clampedStage + 1).coerceAtMost(4)
        } else {
            clampedStage
        }
    }

    fun completeHabit(habit: Habit, today: LocalDate): Habit {
        val todayIso = today.toString()
        if (habit.lastCompletedDate == todayIso) {
            return habit
        }
        val yesterdayIso = today.minusDays(1).toString()
        val newStreak = if (habit.lastCompletedDate == yesterdayIso) {
            habit.streakCount + 1
        } else {
            1
        }
        val newStage = computeStageAfterCompletion(habit.currentStage, newStreak)
        return habit.copy(
            currentStage = newStage,
            lastCompletedDate = todayIso,
            streakCount = newStreak
        )
    }

    fun evaluateMissedDays(
        habit: Habit,
        today: LocalDate,
        existingLogDates: Set<String>,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): WiltEvaluationResult {
        val yesterday = today.minusDays(1)
        val createdDate = Instant.ofEpochMilli(habit.createdAt).atZone(zoneId).toLocalDate()
        val lastCompleted = habit.lastCompletedDate?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        }

        var startDate = if (lastCompleted != null) {
            val nextDay = lastCompleted.plusDays(1)
            if (nextDay.isAfter(createdDate)) nextDay else createdDate
        } else {
            createdDate
        }

        if (startDate.isAfter(yesterday)) {
            return WiltEvaluationResult(
                updatedHabit = habit,
                missedLogs = emptyList(),
                didWilt = false
            )
        }

        // Guard against extreme device clock jumps so DB transactions remain bounded.
        if (ChronoUnit.DAYS.between(startDate, yesterday) > 365) {
            startDate = yesterday.minusDays(365)
        }

        var stage = habit.currentStage.coerceIn(1, 4)
        var streak = habit.streakCount
        val missedLogs = mutableListOf<HabitLog>()
        var didWilt = false

        var cursor = startDate
        while (!cursor.isAfter(yesterday)) {
            val iso = cursor.toString()
            if (iso !in existingLogDates) {
                missedLogs.add(HabitLog(habitId = habit.id, date = iso, completed = false))
                val nextStage = (stage - 1).coerceAtLeast(1)
                if (nextStage < stage) {
                    didWilt = true
                }
                stage = nextStage
                streak = 0
            }
            cursor = cursor.plusDays(1)
        }

        val updatedHabit = if (missedLogs.isNotEmpty()) {
            habit.copy(currentStage = stage, streakCount = streak)
        } else {
            habit
        }

        return WiltEvaluationResult(
            updatedHabit = updatedHabit,
            missedLogs = missedLogs,
            didWilt = didWilt
        )
    }

    fun sevenDayProgressDays(currentStage: Int, streakCount: Int): Int {
        val stage = currentStage.coerceIn(1, 4)
        val streak = streakCount.coerceAtLeast(0)
        return when (stage) {
            4 -> 7
            3 -> if (streak >= 5) streak.coerceAtMost(6) else 5 + (streak % 2)
            2 -> if (streak >= 3) streak.coerceAtMost(4) else 3 + (streak % 2)
            else -> streak.coerceIn(0, 2)
        }
    }

    fun sevenDayProgressFraction(habit: Habit): Float {
        return sevenDayProgressDays(habit.currentStage, habit.streakCount) / 7f
    }

    fun isCompletedToday(habit: Habit, today: LocalDate = LocalDate.now()): Boolean {
        return habit.lastCompletedDate == today.toString()
    }
}
