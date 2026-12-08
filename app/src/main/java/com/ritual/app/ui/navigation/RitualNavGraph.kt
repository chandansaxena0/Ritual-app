package com.ritual.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ritual.app.ui.screens.AddHabitScreen
import com.ritual.app.ui.screens.HomeScreen
import com.ritual.app.ui.screens.StreakCalendarScreen
import com.ritual.app.ui.viewmodel.RitualUiState

private object RitualRoutes {
    const val HOME = "home"
    const val ADD_HABIT = "add_habit"
    const val CALENDAR_PATTERN = "calendar/{habitId}"

    fun calendar(habitId: Long): String = "calendar/$habitId"
}

@Composable
fun RitualNavGraph(
    uiState: RitualUiState,
    onAddHabit: (name: String, emoji: String) -> Unit,
    onCompleteHabitToday: (Long) -> Unit,
    onDeleteHabit: (Long) -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = RitualRoutes.HOME
    ) {
        composable(route = RitualRoutes.HOME) {
            HomeScreen(
                uiState = uiState,
                onAddHabitClick = {
                    navController.navigate(RitualRoutes.ADD_HABIT)
                },
                onHabitClick = { habitId ->
                    navController.navigate(RitualRoutes.calendar(habitId))
                },
                onCalendarClick = { habitId ->
                    navController.navigate(RitualRoutes.calendar(habitId))
                },
                onMarkDone = onCompleteHabitToday
            )
        }

        composable(route = RitualRoutes.ADD_HABIT) {
            AddHabitScreen(
                onBack = { navController.popBackStack() },
                onSave = { name, emoji ->
                    onAddHabit(name, emoji)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = RitualRoutes.CALENDAR_PATTERN,
            arguments = listOf(
                navArgument("habitId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getLong("habitId") ?: -1L
            StreakCalendarScreen(
                uiState = uiState,
                initialHabitId = habitId,
                onBack = { navController.popBackStack() },
                onDeleteHabit = onDeleteHabit
            )
        }
    }
}
