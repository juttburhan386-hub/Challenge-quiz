package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Question
import com.example.model.QuestionReviewItem
import com.example.model.QuizSessionResult
import com.example.ui.components.AnimatedScoreCircle
import com.example.ui.components.GoldenTrophyArtwork
import com.example.ui.components.RoyalCard
import com.example.ui.components.RoyalCosmicBackground
import com.example.ui.components.RoyalGradientButton
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RoyalCardBorder
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldDeep
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun QuizResultScreen(
    result: QuizSessionResult,
    bookmarkedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onPracticeMistakes: (List<Question>) -> Unit,
    onTryAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    val context = LocalContext.current
    var showReview by remember { mutableStateOf(false) }

    BackHandler { onBackHome() }

    val timeMins = result.timeTakenSeconds / 60
    val timeSecs = result.timeTakenSeconds % 60
    val timeLabel = String.format("%02d:%02d", timeMins, timeSecs)
    val wrongQuestions = remember(result) {
        result.reviewItems.filter { !it.isCorrect }.map { it.question }
    }

    RoyalCosmicBackground(showFloatingMarks = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GoldenTrophyArtwork(size = 112.dp, showLaurel = true)

                        Spacer(Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Transparent,
                            modifier = Modifier.fillMaxWidth(0.84f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .background(Brush.horizontalGradient(listOf(RoyalGold, RoyalGoldDeep)))
                                    .padding(vertical = 10.dp, horizontal = 18.dp)
                            ) {
                                Text(
                                    text = "Quiz Completed!",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color(0xFF2B1800),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        RoyalCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp)
                            ) {
                                Text(
                                    text = "Your Score",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(Modifier.height(4.dp))

                                Text(
                                    text = "${result.correctCount} / ${result.totalQuestions}",
                                    fontSize = 42.sp,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(Modifier.height(12.dp))

                                AnimatedScoreCircle(percentage = result.percentage, size = 122.dp)

                                Spacer(Modifier.height(10.dp))

                                Text(
                                    text = result.performanceLevel,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        result.percentage >= 75 -> SuccessGreen
                                        result.percentage >= 50 -> RoyalGold
                                        else -> WarningAmber
                                    }
                                )

                                Spacer(Modifier.height(12.dp))

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Correct Answers: ${result.correctCount}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Wrong Answers: ${result.incorrectCount}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (result.unansweredCount > 0) {
                                        Text(
                                            text = "Unanswered: ${result.unansweredCount}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = WarningAmber
                                        )
                                    }
                                    Text(
                                        text = "Time Taken: $timeLabel • Score ${result.score}/${result.totalMarks}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(Modifier.height(12.dp))

                                Surface(
                                    color = RoyalGold.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = RoyalGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "+${result.pointsAwarded} Points Earned",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = RoyalGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (wrongQuestions.isNotEmpty()) {
                            RoyalGradientButton(
                                onClick = { onPracticeMistakes(wrongQuestions) },
                                isGold = true,
                                height = 52.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("result_practice_mistakes_button")
                            ) {
                                Icon(Icons.Rounded.School, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Practice Mistakes (${wrongQuestions.size} Qs)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        RoyalGradientButton(
                            onClick = onTryAgain,
                            height = 54.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("result_try_again_button")
                        ) {
                            Text("Play Again", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                        }

                        OutlinedButton(
                            onClick = onBackHome,
                            shape = RoundedCornerShape(26.dp),
                            border = BorderStroke(1.2.dp, RoyalCardBorder),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("result_home_button")
                        ) {
                            Text(
                                text = "Home",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = RoyalGold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showReview = !showReview },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, RoyalCardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("result_review_button")
                            ) {
                                Icon(Icons.Rounded.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (showReview) "Hide Review" else "Review Answers")
                            }

                            OutlinedButton(
                                onClick = {
                                    val shareText = "I scored ${result.percentage}% (${result.correctCount}/${result.totalQuestions}) on \"${result.quiz.title}\" in QuizMaster Pro!"
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Quiz Result"))
                                },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, RoyalCardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("result_share_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share Result")
                            }
                        }
                    }
                }

                if (showReview) {
                    item {
                        Text(
                            text = "Answer Explanations",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    itemsIndexed(result.reviewItems, key = { idx, _ -> "rev_$idx" }) { idx, item ->
                        ReviewQuestionCard(
                            index = idx,
                            item = item,
                            isBookmarked = item.question.id in bookmarkedIds,
                            onToggleBookmark = { onToggleBookmark(item.question.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewQuestionCard(
    index: Int,
    item: QuestionReviewItem,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit
) {
    val statusColor = when {
        item.isUnanswered -> WarningAmber
        item.isCorrect -> SuccessGreen
        else -> ErrorRed
    }
    val statusIcon = when {
        item.isUnanswered -> Icons.Rounded.RemoveCircleOutline
        item.isCorrect -> Icons.Rounded.CheckCircle
        else -> Icons.Rounded.Cancel
    }

    RoyalCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(statusIcon, contentDescription = null, tint = statusColor)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Question ${index + 1} • " + when {
                            item.isUnanswered -> "Unanswered"
                            item.isCorrect -> "Correct"
                            else -> "Incorrect"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Bookmark question",
                        tint = if (isBookmarked) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = item.question.prompt,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(10.dp))

            item.question.options.forEachIndexed { optIdx, optText ->
                val isCorrectOpt = optIdx in item.correctIndices
                val isSelectedOpt = optIdx in item.selectedIndices

                val bg = when {
                    isCorrectOpt -> SuccessGreen.copy(alpha = 0.16f)
                    isSelectedOpt && !isCorrectOpt -> ErrorRed.copy(alpha = 0.16f)
                    else -> Color.Transparent
                }
                val textCol = when {
                    isCorrectOpt -> SuccessGreen
                    isSelectedOpt && !isCorrectOpt -> ErrorRed
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }

                Surface(
                    color = bg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${'A' + optIdx}. $optText",
                            style = MaterialTheme.typography.bodyMedium,
                            color = textCol,
                            fontWeight = if (isCorrectOpt || isSelectedOpt) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                        if (isCorrectOpt) {
                            Text("Correct", style = MaterialTheme.typography.labelSmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
                        } else if (isSelectedOpt) {
                            Text("Your pick", style = MaterialTheme.typography.labelSmall, color = ErrorRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (item.question.explanation.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Explanation: ${item.question.explanation}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}
