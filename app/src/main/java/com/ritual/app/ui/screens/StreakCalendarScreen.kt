package com.ritual.app.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ritual.app.data.Habit
import com.ritual.app.domain.PlantStage
import com.ritual.app.domain.PlantStageLogic
import com.ritual.app.ui.components.ProgressRing
import com.ritual.app.ui.theme.RitualBackground
import com.ritual.app.ui.theme.RitualBorder
import com.ritual.app.ui.theme.RitualDanger
import com.ritual.app.ui.theme.RitualGreen
import com.ritual.app.ui.theme.RitualGreenSoft
import com.ritual.app.ui.theme.RitualSurface
import com.ritual.app.ui.theme.RitualSurfaceSubtle
import com.ritual.app.ui.theme.RitualTextPrimary
import com.ritual.app.ui.theme.RitualTextSecondary
import com.ritual.app.ui.viewmodel.RitualUiState
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreakCalendarScreen(
    uiState: RitualUiState,
    initialHabitId: Long,
    onBack: () -> Unit,
    onDeleteHabit: (Long) -> Unit
) {
    val habits = uiState.habits
    var selectedHabitId by remember(initialHabitId) { mutableStateOf(initialHabitId) }
    var visibleMonth by remember { mutableStateOf(YearMonth.from(uiState.today)) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(habits) {
        if (habits.isNotEmpty() && habits.none { it.id == selectedHabitId }) {
            selectedHabitId = habits.first().id
        }
    }

    val selectedHabit = habits.firstOrNull { it.id == selectedHabitId } ?: habits.firstOrNull()

    if (showDeleteDialog && selectedHabit != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = RitualSurface,
            title = {
                Text(
                    text = "Delete \"${selectedHabit.name}\"?",
                    style = MaterialTheme.typography.titleLarge.copy(color = RitualTextPrimary)
                )
            },
            text = {
                Text(
                    text = "This removes the ritual and its completion history from this device.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = RitualTextSecondary)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val idToDelete = selectedHabit.id
                        showDeleteDialog = false
                        onDeleteHabit(idToDelete)
                        if (habits.size <= 1) {
                            onBack()
                        }
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = RitualDanger,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(
                        text = "Cancel",
                        color = RitualTextSecondary
                    )
                }
            }
        )
    }

    Scaffold(
        containerColor = RitualBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Streak Calendar",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = RitualTextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = RitualTextPrimary
                        )
                    }
                },
                actions = {
                    if (selectedHabit != null) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete Ritual",
                                tint = RitualTextSecondary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RitualBackground,
                    scrolledContainerColor = RitualBackground
                )
            )
        }
    ) { innerPadding ->
        if (selectedHabit == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No rituals yet. Add one on the home screen to track your streaks.",
                    style = MaterialTheme.typography.bodyLarge.copy(color = RitualTextSecondary),
                    textAlign = TextAlign.Center
                )
            }
            return@Scaffold
        }

        val completedDates = uiState.completedDatesByHabit[selectedHabit.id].orEmpty()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (habits.size > 1) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = habits, key = { it.id }) { habit ->
                        val isSelected = habit.id == selectedHabit.id
                        Surface(
                            onClick = { selectedHabitId = habit.id },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) RitualGreenSoft else RitualSurface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) RitualGreen else RitualBorder
                            )
                        ) {
                            Text(
                                text = "${habit.emoji} ${habit.name}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isSelected) RitualGreen else RitualTextPrimary,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            HabitSummaryCard(
                habit = selectedHabit,
                totalCompletedDays = completedDates.size,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            MonthCalendarCard(
                month = visibleMonth,
                today = uiState.today,
                completedDates = completedDates,
                onPreviousMonth = { visibleMonth = visibleMonth.minusMonths(1) },
                onNextMonth = { visibleMonth = visibleMonth.plusMonths(1) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun HabitSummaryCard(
    habit: Habit,
    totalCompletedDays: Int,
    modifier: Modifier = Modifier
) {
    val stage = PlantStage.fromLevel(habit.currentStage)
    val progressDays = PlantStageLogic.sevenDayProgressDays(habit.currentStage, habit.streakCount)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = RitualSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, RitualBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(RitualGreenSoft, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(
                    targetState = stage.emoji,
                    animationSpec = tween(durationMillis = 450),
                    label = "calendarPlantCrossfade"
                ) { emoji ->
                    Text(text = emoji, fontSize = 30.sp)
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${habit.emoji} ${habit.name}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = RitualTextPrimary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                val streakText = if (habit.streakCount == 1) "1 day streak" else "${habit.streakCount} day streak"
                Text(
                    text = "$streakText · $totalCompletedDays total · ${stage.title}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = RitualTextSecondary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            ProgressRing(
                progressDays = progressDays,
                size = 44.dp,
                strokeWidth = 4.dp
            )
        }
    }
}

@Composable
private fun MonthCalendarCard(
    month: YearMonth,
    today: LocalDate,
    completedDates: Set<LocalDate>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val monthFormatter = remember {
        DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
    }
    val weekdayLabels = remember {
        listOf("S", "M", "T", "W", "T", "F", "S")
    }

    val daysInMonth = month.lengthOfMonth()
    // Sunday = 0, Monday = 1, ..., Saturday = 6
    val leadingEmptyCells = month.atDay(1).dayOfWeek.value % 7
    val totalCells = ((leadingEmptyCells + daysInMonth + 6) / 7) * 7
    val weeksCount = totalCells / 7

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = RitualSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, RitualBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onPreviousMonth) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "Previous Month",
                        tint = RitualTextPrimary
                    )
                }

                Text(
                    text = month.format(monthFormatter),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = RitualTextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )

                IconButton(onClick = onNextMonth) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Next Month",
                        tint = RitualTextPrimary
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                weekdayLabels.forEach { dayLabel ->
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = RitualTextSecondary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (week in 0 until weeksCount) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (dayCol in 0 until 7) {
                            val cellIndex = week * 7 + dayCol
                            val dayOfMonth = cellIndex - leadingEmptyCells + 1
                            if (dayOfMonth in 1..daysInMonth) {
                                val cellDate = month.atDay(dayOfMonth)
                                val isCompleted = cellDate in completedDates
                                val isToday = cellDate == today
                                CalendarDayCell(
                                    day = dayOfMonth,
                                    isCompleted = isCompleted,
                                    isToday = isToday,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(RitualGreen)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Completed",
                    style = MaterialTheme.typography.labelSmall.copy(color = RitualTextSecondary)
                )
                Spacer(modifier = Modifier.width(18.dp))
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .border(1.5.dp, RitualGreen, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.labelSmall.copy(color = RitualTextSecondary)
                )
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: Int,
    isCompleted: Boolean,
    isToday: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.height(44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (isCompleted) RitualGreenSoft else Color.Transparent)
                .then(
                    if (isToday) {
                        Modifier.border(1.5.dp, RitualGreen, CircleShape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = day.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = if (isCompleted || isToday) RitualGreen else RitualTextPrimary,
                    fontWeight = if (isCompleted || isToday) FontWeight.SemiBold else FontWeight.Normal
                )
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (isCompleted) RitualGreen else Color.Transparent)
        )
    }
}
