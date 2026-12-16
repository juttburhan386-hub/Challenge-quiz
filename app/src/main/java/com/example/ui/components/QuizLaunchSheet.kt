package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SeedCatalog
import com.example.model.Quiz
import com.example.model.QuizCategories
import com.example.model.QuizPlayMode
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.RoyalCardBorder
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurpleButton
import com.example.ui.theme.SuccessGreen
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuizLaunchSheet(
    quiz: Quiz,
    defaultQuestionCount: Int,
    onDismiss: () -> Unit,
    onLaunch: (questionCount: Int, playMode: QuizPlayMode) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val availableCount = remember(quiz.id, quiz.questionCount) {
        val seedCount = SeedCatalog.questionsFor(quiz.id)?.size ?: 0
        maxOf(quiz.questionCount.toInt(), seedCount).coerceAtLeast(1)
    }
    val minSlider = if (availableCount >= 3) 3 else 1
    val initialCount = defaultQuestionCount.coerceIn(minSlider, availableCount)

    var sliderCount by remember(quiz.id, availableCount) { mutableFloatStateOf(initialCount.toFloat()) }
    var selectedMode by remember(quiz.id) { mutableStateOf(QuizPlayMode.TIMED) }

    val chosenCount = sliderCount.roundToInt().coerceIn(1, availableCount)
    val catMeta = QuizCategories.metaFor(quiz.category)
    val estMinutes = ((chosenCount * 45) / 60).coerceAtLeast(1)

    val presetOptions = remember(availableCount) {
        buildList {
            listOf(5, 10, 15, 20).forEach { if (it < availableCount) add(it) }
            add(availableCount)
        }.distinct()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
        ) {
            // Gradient Category & Quiz Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(catMeta.accentColor, catMeta.secondaryColor)))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.22f))
                    ) {
                        Icon(
                            imageVector = catMeta.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${quiz.category} • $availableCount Questions Pool",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = quiz.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Question Count Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Number of Questions",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = RoyalGold.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "$chosenCount of $availableCount Qs",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetOptions.forEach { preset ->
                        val isAll = preset == availableCount
                        FilterChip(
                            selected = chosenCount == preset,
                            onClick = { sliderCount = preset.toFloat() },
                            label = {
                                Text(
                                    text = if (isAll) "All ($preset)" else "$preset Qs",
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalPurpleButton.copy(alpha = 0.28f),
                                selectedLabelColor = BrandSecondary
                            ),
                            modifier = Modifier.testTag("launch_preset_$preset")
                        )
                    }
                }

                if (availableCount > minSlider) {
                    Slider(
                        value = sliderCount,
                        onValueChange = { sliderCount = it },
                        valueRange = minSlider.toFloat()..availableCount.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = RoyalGold,
                            activeTrackColor = RoyalPurpleButton
                        ),
                        modifier = Modifier.testTag("launch_count_slider")
                    )
                }
            }

            // Play Mode Chooser
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quiz Mode",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModeOptionCard(
                        title = "Timed Challenge",
                        subtitle = "~$estMinutes min • Full XP & Streak",
                        icon = Icons.Rounded.Timer,
                        accent = BrandAccent,
                        selected = selectedMode == QuizPlayMode.TIMED,
                        onClick = { selectedMode = QuizPlayMode.TIMED },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("launch_mode_timed")
                    )
                    ModeOptionCard(
                        title = "Practice Mode",
                        subtitle = "Untimed • Instant Explanations",
                        icon = Icons.Rounded.School,
                        accent = SuccessGreen,
                        selected = selectedMode == QuizPlayMode.PRACTICE,
                        onClick = { selectedMode = QuizPlayMode.PRACTICE },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("launch_mode_practice")
                    )
                }
            }

            RoyalGradientButton(
                onClick = { onLaunch(chosenCount, selectedMode) },
                height = 54.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("launch_start_quiz_button")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Play $chosenCount Questions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (selectedMode == QuizPlayMode.TIMED) {
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun ModeOptionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) accent else RoyalCardBorder.copy(alpha = 0.6f)
        ),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
