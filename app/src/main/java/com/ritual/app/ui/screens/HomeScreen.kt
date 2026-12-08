package com.ritual.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ritual.app.domain.PlantStageLogic
import com.ritual.app.ui.components.HabitCard
import com.ritual.app.ui.theme.RitualBackground
import com.ritual.app.ui.theme.RitualBorder
import com.ritual.app.ui.theme.RitualGreen
import com.ritual.app.ui.theme.RitualSurface
import com.ritual.app.ui.theme.RitualTextPrimary
import com.ritual.app.ui.theme.RitualTextSecondary
import com.ritual.app.ui.viewmodel.RitualUiState
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: RitualUiState,
    onAddHabitClick: () -> Unit,
    onHabitClick: (Long) -> Unit,
    onCalendarClick: (Long) -> Unit,
    onMarkDone: (Long) -> Unit
) {
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())
    }
    val completedTodayCount = remember(uiState.habits, uiState.today) {
        uiState.habits.count { PlantStageLogic.isCompletedToday(it, uiState.today) }
    }
    val subtitleText = if (uiState.habits.isEmpty()) {
        uiState.today.format(dateFormatter)
    } else {
        "${uiState.today.format(dateFormatter)} · $completedTodayCount/${uiState.habits.size} done"
    }

    Scaffold(
        containerColor = RitualBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Ritual",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = RitualTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = RitualTextSecondary
                            )
                        )
                    }
                },
                actions = {
                    if (uiState.habits.isNotEmpty()) {
                        IconButton(
                            onClick = { onCalendarClick(uiState.habits.first().id) }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "Streak Calendar",
                                tint = RitualTextPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RitualBackground,
                    scrolledContainerColor = RitualBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddHabitClick,
                containerColor = RitualGreen,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 3.dp,
                    pressedElevation = 1.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add Habit",
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    ) { innerPadding ->
        if (uiState.habits.isEmpty()) {
            EmptyGardenState(
                onCreateClick = onAddHabitClick,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = uiState.habits,
                    key = { it.id }
                ) { habit ->
                    HabitCard(
                        habit = habit,
                        today = uiState.today,
                        onCardClick = { onHabitClick(habit.id) },
                        onMarkDone = { onMarkDone(habit.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyGardenState(
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = RitualSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, RitualBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🌱",
                    fontSize = 52.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Plant your first ritual",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = RitualTextPrimary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Show up daily to grow each seed into a full tree over 7 days (🌱 → 🌿 → 🪴 → 🌳). Miss a day and it wilts back one stage.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = RitualTextSecondary
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = onCreateClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RitualGreen,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add a Habit",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
