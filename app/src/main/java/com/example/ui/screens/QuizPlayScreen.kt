package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Filter2
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.QuestionType
import com.example.model.QuizPlayMode
import com.example.ui.components.CosmicQuizBanner
import com.example.ui.components.RoyalCard
import com.example.ui.components.RoyalCosmicBackground
import com.example.ui.components.RoyalGradientButton
import com.example.ui.components.SoundFeedback
import com.example.ui.components.isRoyalDarkTheme
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RoyalCardBorder
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurpleButton
import com.example.ui.theme.RoyalPurpleGlow
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.QuizEngineState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizPlayScreen(
    engineState: QuizEngineState,
    soundEnabled: Boolean,
    bookmarkedIds: Set<String>,
    onSelectOption: (Int) -> Unit,
    onCheckPracticeAnswer: () -> Unit,
    onUseFiftyFifty: () -> Unit,
    onUseHint: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onGoToQuestion: (Int) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePause: () -> Unit,
    onSubmitQuiz: () -> Unit,
    onExitQuiz: () -> Unit
) {
    var showSubmitConfirm by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var showNavigatorSheet by remember { mutableStateOf(false) }

    BackHandler {
        if (engineState is QuizEngineState.Active) {
            showExitConfirm = true
        } else {
            onExitQuiz()
        }
    }

    RoyalCosmicBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            when (engineState) {
                is QuizEngineState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = BrandSecondary)
                            Spacer(Modifier.height(14.dp))
                            Text("Preparing randomized quiz...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                is QuizEngineState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        Text(
                            text = engineState.message,
                            style = MaterialTheme.typography.titleMedium,
                            color = ErrorRed
                        )
                        Spacer(Modifier.height(16.dp))
                        RoyalGradientButton(onClick = onExitQuiz) {
                            Text("Back to Home", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                is QuizEngineState.Idle -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        RoyalGradientButton(onClick = onExitQuiz) {
                            Text("Return Home", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                is QuizEngineState.Completed -> Unit

                is QuizEngineState.Active -> {
                    val active = engineState
                    val isPractice = active.playMode == QuizPlayMode.PRACTICE
                    val currentQuestion = active.questions[active.currentIndex]
                    val currentSelected = active.selections[active.currentIndex] ?: emptySet()
                    val isCurrentBookmarked = currentQuestion.original.id in bookmarkedIds
                    val isCurrentChecked = isPractice && active.currentIndex in active.checkedInPractice
                    val answeredCount = active.selections.count { it.value.isNotEmpty() }
                    val unansweredCount = active.questions.size - answeredCount

                    val displaySeconds = if (isPractice) active.elapsedSeconds else active.remainingSeconds
                    val mins = displaySeconds / 60
                    val secs = displaySeconds % 60
                    val timeFormatted = String.format("%02d:%02d", mins, secs)
                    val isLowTime = !isPractice && active.remainingSeconds <= 15
                    val progressFraction = (active.currentIndex + 1f) / active.questions.size.coerceAtLeast(1)

                    Column(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxSize()
                    ) {
                        // 1. Top Bar: Timer/Practice Pill + Combo + Bookmark + Navigator + Close
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isPractice) Icons.Rounded.School else Icons.Rounded.Timer,
                                    contentDescription = if (isPractice) "Practice time" else "Remaining time",
                                    tint = when {
                                        isPractice -> SuccessGreen
                                        isLowTime -> ErrorRed
                                        else -> MaterialTheme.colorScheme.onBackground
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (isPractice) "Practice $timeFormatted" else timeFormatted,
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        isPractice -> SuccessGreen
                                        isLowTime -> ErrorRed
                                        else -> MaterialTheme.colorScheme.onBackground
                                    },
                                    modifier = Modifier.testTag("quiz_timer_text")
                                )
                                Spacer(Modifier.width(2.dp))
                                IconButton(
                                    onClick = onTogglePause,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("quiz_pause_button")
                                ) {
                                    Icon(
                                        imageVector = if (active.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                        contentDescription = if (active.isPaused) "Resume quiz" else "Pause quiz",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (active.currentCombo >= 2) {
                                    Surface(
                                        color = RoyalGold.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.padding(end = 6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocalFireDepartment,
                                                contentDescription = null,
                                                tint = RoyalGold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "${active.currentCombo}x",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RoyalGold,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "${active.currentIndex + 1}/${active.questions.size}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                IconButton(
                                    onClick = { onToggleBookmark(currentQuestion.original.id) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("quiz_bookmark_button")
                                ) {
                                    Icon(
                                        imageVector = if (isCurrentBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "Bookmark question",
                                        tint = if (isCurrentBookmarked) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { showNavigatorSheet = true },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("quiz_navigator_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.GridView,
                                        contentDescription = "Question navigator",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { showExitConfirm = true },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("quiz_exit_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Exit quiz",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // 2. Purple Gradient Progress Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (isRoyalDarkTheme()) Color(0xFF231B54) else MaterialTheme.colorScheme.surfaceVariant
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progressFraction.coerceIn(0.05f, 1f))
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Brush.horizontalGradient(listOf(RoyalPurpleButton, BrandSecondary)))
                            )
                        }

                        // 3. Scrollable Question Stage
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CosmicQuizBanner(categoryName = active.quiz.category)

                            // Lifelines Row: 50/50 + Hint
                            val qTypeNow = currentQuestion.original.typeEnum()
                            val canUseFifty = active.fiftyFiftyRemaining > 0 &&
                                qTypeNow == QuestionType.MCQ &&
                                currentQuestion.shuffledOptions.size >= 4 &&
                                active.eliminatedOptions[active.currentIndex].isNullOrEmpty() &&
                                !isCurrentChecked
                            val canUseHint = active.hintsRemaining > 0 &&
                                !active.revealedHints.containsKey(active.currentIndex)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LifelinePillButton(
                                    icon = Icons.Rounded.Filter2,
                                    label = "50/50 (${active.fiftyFiftyRemaining})",
                                    enabled = canUseFifty,
                                    accent = BrandAccent,
                                    onClick = onUseFiftyFifty,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("lifeline_5050_button")
                                )
                                LifelinePillButton(
                                    icon = Icons.Rounded.Lightbulb,
                                    label = "Hint (${active.hintsRemaining})",
                                    enabled = canUseHint,
                                    accent = RoyalGold,
                                    onClick = onUseHint,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("lifeline_hint_button")
                                )
                            }

                            AnimatedContent(
                                targetState = active.currentIndex,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "questionTransition"
                            ) { qIdx ->
                                val q = active.questions[qIdx]
                                val selectedSet = active.selections[qIdx] ?: emptySet()
                                val eliminatedSet = active.eliminatedOptions[qIdx].orEmpty()
                                val hintText = active.revealedHints[qIdx]
                                val qType = q.original.typeEnum()
                                val checkedThis = isPractice && qIdx in active.checkedInPractice

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(11.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (qType == QuestionType.MULTI_SELECT) {
                                        Surface(
                                            color = BrandSecondary.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                text = "Select all that apply • ${q.original.marks} pts",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = BrandSecondary,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = q.original.prompt,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        lineHeight = 28.sp,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )

                                    AnimatedVisibility(visible = !hintText.isNullOrBlank()) {
                                        Surface(
                                            color = RoyalGold.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.6f)),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Lightbulb,
                                                    contentDescription = null,
                                                    tint = RoyalGold,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = hintText ?: "",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }

                                    q.shuffledOptions.forEachIndexed { optIndex, optionText ->
                                        val isEliminated = optIndex in eliminatedSet
                                        val isSelected = optIndex in selectedSet
                                        val isCorrectOpt = optIndex in q.shuffledCorrectIndices
                                        val letter = ('A' + optIndex)
                                        val labelText = if (qType == QuestionType.TRUE_FALSE) {
                                            optionText
                                        } else {
                                            "$letter. $optionText"
                                        }

                                        val cardBg = when {
                                            checkedThis && isCorrectOpt ->
                                                Brush.horizontalGradient(listOf(Color(0xFF15803D), SuccessGreen))
                                            checkedThis && isSelected && !isCorrectOpt ->
                                                Brush.horizontalGradient(listOf(Color(0xFFB91C1C), ErrorRed))
                                            !checkedThis && isSelected ->
                                                Brush.horizontalGradient(listOf(Color(0xFF16A34A), SuccessGreen))
                                            else -> null
                                        }
                                        val borderColor = when {
                                            checkedThis && isCorrectOpt -> Color(0xFF4ADE80)
                                            checkedThis && isSelected && !isCorrectOpt -> ErrorRed
                                            isSelected -> Color(0xFF4ADE80)
                                            else -> RoyalCardBorder
                                        }
                                        val contentColor = when {
                                            checkedThis && (isCorrectOpt || isSelected) -> Color.White
                                            isSelected -> Color.White
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (cardBg != null) Color.Transparent else MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(
                                                width = if (isSelected || (checkedThis && isCorrectOpt)) 1.5.dp else 1.dp,
                                                color = borderColor
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .alpha(if (isEliminated) 0.35f else 1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable(enabled = !active.isPaused && !active.isSubmitting && !isEliminated && !checkedThis) {
                                                    SoundFeedback.playTap(soundEnabled)
                                                    onSelectOption(optIndex)
                                                }
                                                .testTag("option_${qIdx}_$optIndex")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .then(if (cardBg != null) Modifier.background(cardBg) else Modifier)
                                                    .padding(horizontal = 16.dp, vertical = 15.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = labelText,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = if (isSelected || (checkedThis && isCorrectOpt)) FontWeight.Bold else FontWeight.Medium,
                                                        textDecoration = if (isEliminated) TextDecoration.LineThrough else TextDecoration.None,
                                                        color = contentColor,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    if (checkedThis && isSelected && !isCorrectOpt) {
                                                        Spacer(Modifier.width(10.dp))
                                                        Icon(
                                                            imageVector = Icons.Rounded.Cancel,
                                                            contentDescription = "Incorrect",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(22.dp)
                                                        )
                                                    } else if (isSelected || (checkedThis && isCorrectOpt)) {
                                                        Spacer(Modifier.width(10.dp))
                                                        Icon(
                                                            imageVector = Icons.Rounded.CheckCircle,
                                                            contentDescription = "Selected",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(22.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Practice Mode Multi-Select Check Button
                                    if (isPractice && qType == QuestionType.MULTI_SELECT && !checkedThis && selectedSet.isNotEmpty()) {
                                        RoyalGradientButton(
                                            onClick = onCheckPracticeAnswer,
                                            isGold = true,
                                            height = 46.dp,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Check Answer", fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    // Instant Explanation Card in Practice Mode
                                    AnimatedVisibility(visible = checkedThis && q.original.explanation.isNotBlank()) {
                                        val isUserRight = selectedSet == q.shuffledCorrectIndices
                                        Surface(
                                            color = (if (isUserRight) SuccessGreen else BrandSecondary).copy(alpha = 0.14f),
                                            border = BorderStroke(
                                                1.dp,
                                                (if (isUserRight) SuccessGreen else BrandSecondary).copy(alpha = 0.55f)
                                            ),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Text(
                                                    text = if (isUserRight) "Correct!" else "Explanation",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (isUserRight) SuccessGreen else BrandSecondary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = q.original.explanation,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Bottom Action Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (active.currentIndex > 0) {
                                OutlinedButton(
                                    onClick = onPrevious,
                                    enabled = !active.isSubmitting,
                                    shape = RoundedCornerShape(26.dp),
                                    border = BorderStroke(1.2.dp, RoyalCardBorder),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                                    modifier = Modifier
                                        .height(54.dp)
                                        .testTag("quiz_prev_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Back", fontWeight = FontWeight.SemiBold)
                                }
                            }

                            val isLast = active.currentIndex >= active.questions.lastIndex
                            RoyalGradientButton(
                                onClick = {
                                    if (isLast) showSubmitConfirm = true else onNext()
                                },
                                enabled = !active.isSubmitting,
                                height = 54.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag(if (isLast) "quiz_submit_button" else "quiz_next_button")
                            ) {
                                if (active.isSubmitting) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Submitting...", fontWeight = FontWeight.Bold)
                                } else if (isLast) {
                                    Text("Finish Quiz", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(8.dp))
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                } else {
                                    Text("Next", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(8.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                                }
                            }
                        }
                    }

                    // Pause Overlay
                    if (active.isPaused) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.72f))
                                .padding(24.dp)
                        ) {
                            RoyalCard(modifier = Modifier.widthIn(max = 360.dp)) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(24.dp)
                                ) {
                                    Text(
                                        text = "Quiz Paused",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "$answeredCount of ${active.questions.size} answered • $timeFormatted",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(20.dp))
                                    RoyalGradientButton(
                                        onClick = onTogglePause,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Resume Quiz", fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    TextButton(onClick = { showSubmitConfirm = true }) {
                                        Text("Submit Now", color = BrandSecondary)
                                    }
                                }
                            }
                        }
                    }

                    // Question Navigator Bottom Sheet
                    if (showNavigatorSheet) {
                        ModalBottomSheet(onDismissRequest = { showNavigatorSheet = false }) {
                            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                                Text(
                                    text = "Question Navigator ($answeredCount/${active.questions.size} answered)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(14.dp))
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(5),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.height(240.dp)
                                ) {
                                    items(active.questions.size) { index ->
                                        val isAnswered = !active.selections[index].isNullOrEmpty()
                                        val isCurrent = index == active.currentIndex
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isCurrent -> RoyalPurpleGlow
                                                        isAnswered -> SuccessGreen
                                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                                    }
                                                )
                                                .clickable {
                                                    onGoToQuestion(index)
                                                    showNavigatorSheet = false
                                                }
                                        ) {
                                            Text(
                                                text = "${index + 1}",
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCurrent || isAnswered) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                        }
                    }

                    // Submit Confirmation Dialog
                    if (showSubmitConfirm) {
                        AlertDialog(
                            onDismissRequest = { showSubmitConfirm = false },
                            title = { Text("Finish Quiz?") },
                            text = {
                                Text(
                                    if (unansweredCount > 0) {
                                        "You have $unansweredCount unanswered question(s). Submit now?"
                                    } else {
                                        "All ${active.questions.size} questions answered! Ready to see your score?"
                                    }
                                )
                            },
                            confirmButton = {
                                RoyalGradientButton(
                                    onClick = {
                                        showSubmitConfirm = false
                                        SoundFeedback.playSuccess(soundEnabled)
                                        onSubmitQuiz()
                                    },
                                    height = 42.dp
                                ) {
                                    Text("Confirm Submit", fontWeight = FontWeight.Bold)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showSubmitConfirm = false }) {
                                    Text("Review Questions")
                                }
                            }
                        )
                    }

                    // Exit Confirmation Dialog
                    if (showExitConfirm) {
                        AlertDialog(
                            onDismissRequest = { showExitConfirm = false },
                            title = { Text("Leave Quiz?") },
                            text = { Text("Your current quiz progress will not be saved if you exit now.") },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        showExitConfirm = false
                                        onExitQuiz()
                                    }
                                ) {
                                    Text("Leave", color = ErrorRed)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showExitConfirm = false }) {
                                    Text("Stay")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LifelinePillButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (enabled) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(
            1.dp,
            if (enabled) accent.copy(alpha = 0.65f) else RoyalCardBorder.copy(alpha = 0.35f)
        ),
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}
