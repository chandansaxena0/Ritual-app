package com.ritual.app.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ritual.app.domain.PlantStageLogic
import com.ritual.app.ui.theme.RitualBackground
import com.ritual.app.ui.theme.RitualBorder
import com.ritual.app.ui.theme.RitualGreen
import com.ritual.app.ui.theme.RitualGreenSoft
import com.ritual.app.ui.theme.RitualSurface
import com.ritual.app.ui.theme.RitualSurfaceSubtle
import com.ritual.app.ui.theme.RitualTextPrimary
import com.ritual.app.ui.theme.RitualTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitScreen(
    onBack: () -> Unit,
    onSave: (name: String, emoji: String) -> Unit
) {
    var habitName by rememberSaveable { mutableStateOf("") }
    var selectedEmoji by rememberSaveable { mutableStateOf(PlantStageLogic.PRESET_EMOJIS.first()) }

    val canSave = habitName.trim().isNotEmpty()

    Scaffold(
        containerColor = RitualBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "New Ritual",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RitualBackground,
                    scrolledContainerColor = RitualBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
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
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Habit Name",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = RitualTextPrimary
                            )
                        )
                        OutlinedTextField(
                            value = habitName,
                            onValueChange = { if (it.length <= 40) habitName = it },
                            placeholder = {
                                Text(
                                    text = "e.g., Drink 8 glasses of water",
                                    color = RitualTextSecondary
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (canSave) {
                                        onSave(habitName.trim(), selectedEmoji)
                                    }
                                }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RitualGreen,
                                unfocusedBorderColor = RitualBorder,
                                cursorColor = RitualGreen,
                                focusedTextColor = RitualTextPrimary,
                                unfocusedTextColor = RitualTextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Pick an Icon",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = RitualTextPrimary
                            )
                        )
                        val rows = PlantStageLogic.PRESET_EMOJIS.chunked(6)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.forEach { rowEmojis ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    rowEmojis.forEach { emoji ->
                                        EmojiOptionTile(
                                            emoji = emoji,
                                            isSelected = emoji == selectedEmoji,
                                            onClick = { selectedEmoji = emoji }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RitualSurfaceSubtle,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "🌱 Day 1  →  🌿 Day 3  →  🪴 Day 5  →  🌳 Day 7",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = RitualGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = "Starts as a seed. Complete daily to grow your plant; miss a day and it wilts back one stage.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = RitualTextSecondary
                                )
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { onSave(habitName.trim(), selectedEmoji) },
                enabled = canSave,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RitualGreen,
                    contentColor = Color.White,
                    disabledContainerColor = RitualBorder,
                    disabledContentColor = RitualTextSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Save Ritual",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun EmojiOptionTile(
    emoji: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "emojiTileScale"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) RitualGreenSoft else RitualSurfaceSubtle,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) RitualGreen else RitualBorder
        ),
        modifier = Modifier
            .size(46.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = emoji,
                fontSize = 22.sp
            )
        }
    }
}
