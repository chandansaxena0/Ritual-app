package com.ritual.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ritual.app.ui.navigation.RitualNavGraph
import com.ritual.app.ui.theme.RitualTheme
import com.ritual.app.ui.viewmodel.RitualViewModel
import com.ritual.app.ui.viewmodel.RitualViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        val repository = (application as RitualApplication).repository

        setContent {
            val viewModel: RitualViewModel = viewModel(
                factory = RitualViewModelFactory(repository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDailyState()
            }

            RitualTheme {
                RitualNavGraph(
                    uiState = uiState,
                    onAddHabit = viewModel::addHabit,
                    onCompleteHabitToday = viewModel::completeHabitToday,
                    onDeleteHabit = viewModel::deleteHabit
                )
            }
        }
    }
}
