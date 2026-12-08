package com.ritual.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ritual.app.data.Habit
import com.ritual.app.domain.PlantStage
import com.ritual.app.domain.PlantStageLogic
import com.ritual.app.ui.theme.RitualAmber
import com.ritual.app.ui.theme.RitualBorder
import com.ritual.app.ui.theme.RitualGreen
import com.ritual.app.ui.theme.RitualGreenSoft
import com.ritual.app.ui.theme.RitualSurface
import com.ritual.app.ui.theme.RitualSurfaceSubtle
import com.ritual.app.ui.theme.RitualTextPrimary
import com.ritual.app.ui.theme.RitualTextSecondary
import kotlinx.coroutines.delay
import java.time.LocalDate

@Composable
fun HabitCard(
    habit: Habit,
    today: LocalDate,
    onCardClick: () -> Unit,
    onMarkDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val plantStage = PlantStage.fromLevel(habit.currentStage)
    val isCompletedToday = PlantStageLogic.isCompletedToday(habit, today)
    val progressDays = PlantStageLogic.sevenDayProgressDays(habit.currentStage, habit.streakCount)

    // Animation 4: Slight scale-down on card tap
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cardPressScale"
    )

    // Animation 1 & 2 state: Spring bounce and floating sparkle on completion
    var isBouncing by remember { mutableStateOf(false) }
    var showSparkle by remember { mutableStateOf(false) }

    LaunchedEffect(isBouncing) {
        if (isBouncing) {
            delay(260L)
            isBouncing = false
        }
    }

    LaunchedEffect(showSparkle) {
        if (showSparkle) {
            delay(240L)
            showSparkle = false
        }
    }

    val plantScale by animateFloatAsState(
        targetValue = if (isBouncing) 1.38f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "plantBounce"
    )

    Card(
        onClick = onCardClick,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = RitualSurface),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 1.dp
        ),
        border = BorderStroke(1.dp, RitualBorder),
        interactionSource = interactionSource
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Large animated plant stage emoji + floating sparkle
            Box(
                modifier = Modifier.size(64.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .background(
                            color = if (isCompletedToday) RitualGreenSoft else RitualSurfaceSubtle,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Animation 3: Crossfade on plant stage transitions
                    Crossfade(
                        targetState = plantStage.emoji,
                        animationSpec = tween(durationMillis = 500),
                        label = "plantStageCrossfade"
                    ) { stageEmoji ->
                        Text(
                            text = stageEmoji,
                            fontSize = 34.sp,
                            modifier = Modifier.graphicsLayer {
                                scaleX = plantScale
                                scaleY = plantScale
                            }
                        )
                    }
                }

                // Animation 2: Floating ✨ emoji upward + fade out
                AnimatedVisibility(
                    visible = showSparkle,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-6).dp),
                    enter = fadeIn(animationSpec = tween(durationMillis = 150)) +
                        slideInVertically(
                            animationSpec = tween(durationMillis = 220),
                            initialOffsetY = { it / 2 }
                        ),
                    exit = fadeOut(animationSpec = tween(durationMillis = 650)) +
                        slideOutVertically(
                            animationSpec = tween(durationMillis = 650),
                            targetOffsetY = { -it }
                        )
                ) {
                    Text(
                        text = "✨",
                        fontSize = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Right: Habit name + progress ring (top), current streak + Done button (bottom)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${habit.emoji} ${habit.name}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = RitualTextPrimary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )

                    ProgressRing(
                        progressDays = progressDays,
                        size = 38.dp,
                        strokeWidth = 3.5.dp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val streakLabel = when {
                        habit.streakCount > 0 -> {
                            val dayWord = if (habit.streakCount == 1) "day" else "days"
                            "${habit.streakCount} $dayWord streak · ${plantStage.title}"
                        }
                        habit.currentStage > 1 -> "Wilted · ${plantStage.title}"
                        else -> "0 day streak · ${plantStage.title}"
                    }

                    Text(
                        text = streakLabel,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = when {
                                habit.streakCount > 0 -> RitualGreen
                                habit.currentStage > 1 -> RitualAmber
                                else -> RitualTextSecondary
                            },
                            fontWeight = if (habit.streakCount > 0) FontWeight.Medium else FontWeight.Normal
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )

                    Button(
                        onClick = {
                            if (!isCompletedToday) {
                                isBouncing = true
                                showSparkle = true
                                onMarkDone()
                            }
                        },
                        enabled = !isCompletedToday,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.defaultMinSize(minWidth = 64.dp, minHeight = 32.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RitualGreen,
                            contentColor = Color.White,
                            disabledContainerColor = RitualGreenSoft,
                            disabledContentColor = RitualGreen
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp,
                            disabledElevation = 0.dp
                        )
                    ) {
                        if (isCompletedToday) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Completed",
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = "Done",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}
