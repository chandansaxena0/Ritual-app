package com.ritual.app.domain

import com.ritual.app.data.Habit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class PlantStageLogicTest {

    private val zone = ZoneOffset.UTC

    private fun habitOn(createdDate: LocalDate): Habit {
        return Habit(
            id = 1L,
            name = "Meditate",
            emoji = "🧘",
            createdAt = createdDate.atStartOfDay(zone).toInstant().toEpochMilli(),
            currentStage = 1,
            lastCompletedDate = null,
            streakCount = 0
        )
    }

    @Test
    fun sevenDayStreakGrowsThroughAllPlantStages() {
        val day1 = LocalDate.of(2026, 12, 1)
        var habit = habitOn(day1)

        val expectedStages = listOf(1, 1, 2, 2, 3, 3, 4)
        for (i in 0 until 7) {
            val date = day1.plusDays(i.toLong())
            habit = PlantStageLogic.completeHabit(habit, date)
            assertEquals(i + 1, habit.streakCount)
            assertEquals(expectedStages[i], habit.currentStage)
            assertEquals(i + 1, PlantStageLogic.sevenDayProgressDays(habit.currentStage, habit.streakCount))
        }
    }

    @Test
    fun completingTwiceSameDayIsIdempotent() {
        val day1 = LocalDate.of(2026, 12, 1)
        val first = PlantStageLogic.completeHabit(habitOn(day1), day1)
        val second = PlantStageLogic.completeHabit(first, day1)
        assertEquals(first, second)
    }

    @Test
    fun missingOneDayWiltsPlantByOneStageAndIsIdempotent() {
        val day1 = LocalDate.of(2026, 12, 1)
        var habit = habitOn(day1)
        for (i in 0 until 7) {
            habit = PlantStageLogic.completeHabit(habit, day1.plusDays(i.toLong()))
        }
        assertEquals(4, habit.currentStage)
        assertEquals(7, habit.streakCount)

        // Day 8 (Dec 8) missed; evaluate on Day 9 (Dec 9)
        val day9 = day1.plusDays(8)
        val eval1 = PlantStageLogic.evaluateMissedDays(
            habit = habit,
            today = day9,
            existingLogDates = emptySet(),
            zoneId = zone
        )
        assertTrue(eval1.didWilt)
        assertEquals(3, eval1.updatedHabit.currentStage)
        assertEquals(0, eval1.updatedHabit.streakCount)
        assertEquals(1, eval1.missedLogs.size)
        assertEquals("2026-12-08", eval1.missedLogs.first().date)
        assertFalse(eval1.missedLogs.first().completed)

        // Re-evaluating later the same day must not wilt a second time
        val eval2 = PlantStageLogic.evaluateMissedDays(
            habit = eval1.updatedHabit,
            today = day9,
            existingLogDates = eval1.missedLogs.map { it.date }.toSet(),
            zoneId = zone
        )
        assertFalse(eval2.didWilt)
        assertTrue(eval2.missedLogs.isEmpty())
        assertEquals(3, eval2.updatedHabit.currentStage)
    }

    @Test
    fun wiltedPlantRecoversStageAfterTwoConsecutiveCompletions() {
        val day1 = LocalDate.of(2026, 12, 1)
        val wiltedHabit = habitOn(day1).copy(
            currentStage = 3,
            lastCompletedDate = "2026-12-07",
            streakCount = 0
        )

        val afterDay1Back = PlantStageLogic.completeHabit(wiltedHabit, LocalDate.of(2026, 12, 9))
        assertEquals(1, afterDay1Back.streakCount)
        assertEquals(3, afterDay1Back.currentStage)
        assertEquals(6, PlantStageLogic.sevenDayProgressDays(afterDay1Back.currentStage, afterDay1Back.streakCount))

        val afterDay2Back = PlantStageLogic.completeHabit(afterDay1Back, LocalDate.of(2026, 12, 10))
        assertEquals(2, afterDay2Back.streakCount)
        assertEquals(4, afterDay2Back.currentStage)
        assertEquals(7, PlantStageLogic.sevenDayProgressDays(afterDay2Back.currentStage, afterDay2Back.streakCount))
    }

    @Test
    fun plantNeverWiltsBelowSeedStageOne() {
        val day1 = LocalDate.of(2026, 12, 1)
        val eval = PlantStageLogic.evaluateMissedDays(
            habit = habitOn(day1),
            today = LocalDate.of(2026, 12, 5),
            existingLogDates = emptySet(),
            zoneId = zone
        )
        assertEquals(1, eval.updatedHabit.currentStage)
        assertEquals(4, eval.missedLogs.size)
    }
}
