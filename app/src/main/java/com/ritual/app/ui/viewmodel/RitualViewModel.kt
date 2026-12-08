package com.ritual.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ritual.app.data.Habit
import com.ritual.app.data.HabitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class RitualUiState(
    val habits: List<Habit> = emptyList(),
    val completedDatesByHabit: Map<Long, Set<LocalDate>> = emptyMap(),
    val allCompletedDates: Set<LocalDate> = emptySet(),
    val today: LocalDate = LocalDate.now()
)

class RitualViewModel(
    private val repository: HabitRepository
) : ViewModel() {

    private val currentDate = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<RitualUiState> = combine(
        repository.observeHabits(),
        repository.observeCompletedLogs(),
        currentDate
    ) { habits, completedLogs, today ->
        val byHabit = mutableMapOf<Long, MutableSet<LocalDate>>()
        val allDates = mutableSetOf<LocalDate>()

        for (log in completedLogs) {
            val parsedDate = runCatching { LocalDate.parse(log.date) }.getOrNull() ?: continue
            byHabit.getOrPut(log.habitId) { mutableSetOf() }.add(parsedDate)
            allDates.add(parsedDate)
        }

        RitualUiState(
            habits = habits,
            completedDatesByHabit = byHabit,
            allCompletedDates = allDates,
            today = today
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = RitualUiState()
    )

    init {
        refreshDailyState()
    }

    fun refreshDailyState() {
        val today = LocalDate.now()
        currentDate.value = today
        viewModelScope.launch {
            repository.evaluateMissedDays(today = today)
        }
    }

    fun addHabit(name: String, emoji: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addHabit(name = name, emoji = emoji)
        }
    }

    fun completeHabitToday(habitId: Long) {
        val today = LocalDate.now()
        currentDate.value = today
        viewModelScope.launch {
            repository.completeHabitToday(habitId = habitId, today = today)
        }
    }

    fun deleteHabit(habitId: Long) {
        viewModelScope.launch {
            repository.deleteHabit(habitId = habitId)
        }
    }
}
