package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SeedCatalog
import com.example.model.Difficulty
import com.example.model.Question
import com.example.model.QuestionType
import com.example.model.Quiz
import com.example.model.QuizCategories
import com.example.model.QuizPlayMode
import com.example.ui.components.EmptyStateView
import com.example.ui.components.QuizCard
import com.example.ui.components.RoyalCard
import com.example.ui.components.RoyalCosmicBackground
import com.example.ui.components.RoyalGradientButton
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.RoyalCardBorder
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurpleButton
import com.example.ui.theme.SuccessGreen
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomQuizStudioScreen(
    currentUserId: String,
    isAdmin: Boolean,
    allQuizzes: List<Quiz>,
    bookmarkedIds: Set<String>,
    initialTab: Int = 0,
    onLaunchCustomMix: (Quiz, List<Question>, Int, QuizPlayMode) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onStartQuiz: (Quiz) -> Unit,
    onOpenAdminStudio: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    var activeTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab) }
    var selectedCategories by rememberSaveable { mutableStateOf(listOf("General Knowledge", "Science")) }
    var selectedDifficulty by rememberSaveable { mutableStateOf<Difficulty?>(null) }
    var selectedType by rememberSaveable { mutableStateOf<QuestionType?>(null) }
    var sliderCount by rememberSaveable { mutableFloatStateOf(10f) }
    var playMode by rememberSaveable { mutableStateOf(QuizPlayMode.TIMED) }

    if (onBack != null) {
        BackHandler { onBack() }
    }

    val matchingQuestions = remember(selectedCategories, selectedDifficulty, selectedType) {
        SeedCatalog.queryBankQuestions(
            categories = selectedCategories.toSet(),
            difficulty = selectedDifficulty,
            questionType = selectedType
        )
    }
    val maxPool = matchingQuestions.size.coerceAtMost(50).coerceAtLeast(1)
    val clampedCount = sliderCount.roundToInt().coerceIn(1, maxPool)
    val bookmarkedQuestions = remember(bookmarkedIds) { SeedCatalog.questionsByIds(bookmarkedIds) }
    val myQuizzes = remember(allQuizzes, currentUserId) {
        allQuizzes.filter { it.creatorId == currentUserId && !it.builtIn }
    }

    RoyalCosmicBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("custom_studio_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                } else {
                    Spacer(Modifier.width(48.dp))
                }

                Text(
                    text = "Custom Quiz Studio",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.width(48.dp))
            }

            // 3-Tab Pill Switcher
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                val tabs = listOf(
                    "Mix Builder",
                    "Saved (${bookmarkedQuestions.size})",
                    "My Quizzes (${myQuizzes.size})"
                )
                tabs.forEachIndexed { idx, label ->
                    val selected = activeTab == idx
                    Surface(
                        color = if (selected) RoyalPurpleButton else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (selected) BrandSecondary else RoyalCardBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { activeTab = idx }
                            .testTag("custom_tab_$idx")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (isAdmin && activeTab != 1) {
                    item {
                        ElevatedCard(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_admin_studio_card")
                                .clickable { onOpenAdminStudio() }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Admin Quiz Studio (Verified)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Create/edit catalog quizzes, publish & post announcements",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }

                when (activeTab) {
                    // TAB 0: Custom Mix Builder
                    0 -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF311068), Color(0xFF4C1D95), Color(0xFF1D4ED8))
                                        )
                                    )
                                    .padding(18.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color.White.copy(alpha = 0.16f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Tune,
                                            contentDescription = null,
                                            tint = RoyalGold,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${SeedCatalog.totalCuratedQuestionsCount}+ QUESTION BANK",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Build Your Own Quiz",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = "Mix any categories, choose difficulty, and play only the exact number of questions you pick.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                    }
                                }
                            }
                        }

                        // Step 1: Categories Multi-Select
                        item {
                            RoyalCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "1. Pick Subjects (${if (selectedCategories.isEmpty()) "All 15" else selectedCategories.size})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row {
                                            TextButton(onClick = {
                                                selectedCategories = QuizCategories.ALL.map { it.name }
                                            }) {
                                                Text("All 15", color = RoyalGold)
                                            }
                                            TextButton(onClick = { selectedCategories = emptyList() }) {
                                                Text("Reset")
                                            }
                                        }
                                    }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        QuizCategories.ALL.forEach { meta ->
                                            val isSelected = meta.name in selectedCategories
                                            val count = SeedCatalog.questionCountForCategory(meta.name)
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = {
                                                    selectedCategories = if (isSelected) {
                                                        selectedCategories - meta.name
                                                    } else {
                                                        selectedCategories + meta.name
                                                    }
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = meta.icon,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                },
                                                label = { Text("${meta.name} ($count)") },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = meta.accentColor.copy(alpha = 0.25f),
                                                    selectedLabelColor = MaterialTheme.colorScheme.onSurface
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Step 2: Difficulty, Type & Exact Question Count
                        item {
                            RoyalCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "2. Filters & Question Count",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Surface(
                                            color = BrandAccent.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                text = "${matchingQuestions.size} Qs Ready",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = BrandAccent,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Text("Difficulty", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = selectedDifficulty == null,
                                            onClick = { selectedDifficulty = null },
                                            label = { Text("All Levels") }
                                        )
                                        Difficulty.entries.forEach { diff ->
                                            FilterChip(
                                                selected = selectedDifficulty == diff,
                                                onClick = { selectedDifficulty = diff },
                                                label = { Text(diff.label) }
                                            )
                                        }
                                    }

                                    Text("Question Type", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = selectedType == null,
                                            onClick = { selectedType = null },
                                            label = { Text("Mixed") }
                                        )
                                        QuestionType.entries.forEach { qt ->
                                            FilterChip(
                                                selected = selectedType == qt,
                                                onClick = { selectedType = qt },
                                                label = { Text(qt.label) }
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Questions to Play: $clampedCount",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = RoyalGold
                                        )
                                        Text(
                                            text = "Max $maxPool",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(5, 10, 15, 20, 30, 50)
                                            .filter { it <= maxPool }
                                            .ifEmpty { listOf(maxPool) }
                                            .forEach { preset ->
                                                FilterChip(
                                                    selected = clampedCount == preset,
                                                    onClick = { sliderCount = preset.toFloat() },
                                                    label = { Text("$preset Qs") }
                                                )
                                            }
                                    }

                                    if (maxPool > 1) {
                                        Slider(
                                            value = clampedCount.toFloat(),
                                            onValueChange = { sliderCount = it },
                                            valueRange = 1f..maxPool.toFloat(),
                                            colors = SliderDefaults.colors(
                                                thumbColor = RoyalGold,
                                                activeTrackColor = RoyalPurpleButton
                                            ),
                                            modifier = Modifier.testTag("custom_count_slider")
                                        )
                                    }

                                    Text("Play Mode", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = playMode == QuizPlayMode.TIMED,
                                            onClick = { playMode = QuizPlayMode.TIMED },
                                            leadingIcon = { Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                            label = { Text("Timed Challenge") }
                                        )
                                        FilterChip(
                                            selected = playMode == QuizPlayMode.PRACTICE,
                                            onClick = { playMode = QuizPlayMode.PRACTICE },
                                            leadingIcon = { Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                            label = { Text("Untimed Practice") }
                                        )
                                    }

                                    RoyalGradientButton(
                                        onClick = {
                                            if (matchingQuestions.isNotEmpty()) {
                                                val titleCats = when {
                                                    selectedCategories.isEmpty() || selectedCategories.size >= 15 -> "All Subjects Mega Mix"
                                                    selectedCategories.size == 1 -> "${selectedCategories.first()} Custom"
                                                    else -> "${selectedCategories.take(2).joinToString(" & ")} Mix"
                                                }
                                                val catLabel = selectedCategories.singleOrNull() ?: "General Knowledge"
                                                val customQuiz = Quiz(
                                                    id = "custom_mix_${System.currentTimeMillis()}",
                                                    creatorId = currentUserId,
                                                    creatorName = "Custom Mix",
                                                    title = titleCats,
                                                    description = "Custom $clampedCount-question session (${playMode.label})",
                                                    category = catLabel,
                                                    difficulty = (selectedDifficulty ?: Difficulty.MEDIUM).name,
                                                    durationMinutes = ((clampedCount * 45) / 60).coerceAtLeast(2).toLong(),
                                                    totalMarks = clampedCount * 10L,
                                                    questionCount = clampedCount.toLong(),
                                                    published = false,
                                                    builtIn = true
                                                )
                                                onLaunchCustomMix(customQuiz, matchingQuestions, clampedCount, playMode)
                                            }
                                        },
                                        enabled = matchingQuestions.isNotEmpty(),
                                        height = 54.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("start_custom_mix_button")
                                    ) {
                                        Icon(Icons.Rounded.Shuffle, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (matchingQuestions.isEmpty()) "No Matching Questions" else "Play $clampedCount Questions Now",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // TAB 1: Saved Bookmarks
                    1 -> {
                        if (bookmarkedQuestions.isEmpty()) {
                            item {
                                EmptyStateView(
                                    icon = Icons.Rounded.BookmarkBorder,
                                    title = "No bookmarked questions yet",
                                    subtitle = "Tap the Bookmark icon while playing or reviewing any quiz to save tricky questions here!"
                                )
                            }
                        } else {
                            item {
                                RoyalGradientButton(
                                    onClick = {
                                        val bmQuiz = Quiz(
                                            id = "bookmarks_drill_${System.currentTimeMillis()}",
                                            creatorId = currentUserId,
                                            creatorName = "Bookmarks",
                                            title = "Bookmarked Questions Drill",
                                            description = "Review and master your ${bookmarkedQuestions.size} saved questions",
                                            category = "General Knowledge",
                                            difficulty = Difficulty.MEDIUM.name,
                                            durationMinutes = ((bookmarkedQuestions.size * 45) / 60).coerceAtLeast(2).toLong(),
                                            totalMarks = bookmarkedQuestions.size * 10L,
                                            questionCount = bookmarkedQuestions.size.toLong(),
                                            published = false,
                                            builtIn = true
                                        )
                                        onLaunchCustomMix(bmQuiz, bookmarkedQuestions, bookmarkedQuestions.size, QuizPlayMode.PRACTICE)
                                    },
                                    isGold = true,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Practice All ${bookmarkedQuestions.size} Bookmarked Qs", fontWeight = FontWeight.Bold)
                                }
                            }

                            items(bookmarkedQuestions, key = { it.id }) { q ->
                                RoyalCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = q.typeEnum().label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = BrandSecondary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            IconButton(onClick = { onToggleBookmark(q.id) }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Bookmark,
                                                    contentDescription = "Remove bookmark",
                                                    tint = RoyalGold
                                                )
                                            }
                                        }
                                        Text(
                                            text = q.prompt,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        q.options.forEachIndexed { idx, opt ->
                                            val isCorrect = idx.toLong() in q.correctIndices
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = if (isCorrect) SuccessGreen else MaterialTheme.colorScheme.outline,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = opt,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isCorrect) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (q.explanation.isNotBlank()) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = q.explanation,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // TAB 2: User Created Quizzes
                    else -> {
                        if (myQuizzes.isEmpty()) {
                            item {
                                EmptyStateView(
                                    icon = Icons.AutoMirrored.Rounded.LibraryBooks,
                                    title = "No custom published quizzes yet",
                                    subtitle = "Use Mix Builder on the first tab to build custom question sessions anytime across all 15 subjects!"
                                )
                            }
                        } else {
                            items(myQuizzes, key = { it.id }) { quiz ->
                                QuizCard(quiz = quiz, onStartQuiz = onStartQuiz)
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}
