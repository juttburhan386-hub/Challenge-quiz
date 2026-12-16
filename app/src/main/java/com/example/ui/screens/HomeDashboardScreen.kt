package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.SeedCatalog
import com.example.model.Announcement
import com.example.model.Quiz
import com.example.model.QuizAttempt
import com.example.model.QuizCategories
import com.example.model.UserProfile
import com.example.ui.components.AppStrings
import com.example.ui.components.GoldenTrophyArtwork
import com.example.ui.components.ProgressBarChart
import com.example.ui.components.QuizCard
import com.example.ui.components.QuizProLogoText
import com.example.ui.components.RoyalCard
import com.example.ui.components.RoyalCosmicBackground
import com.example.ui.components.isRoyalDarkTheme
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.RoyalCardBorder
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class HomeQuickCategory(
    val categoryKey: String,
    val displayLabel: String,
    val topColor: Color,
    val bottomColor: Color
)

private val HomeTileCategories = listOf(
    HomeQuickCategory("Science", "Science", Color(0xFF3B82F6), Color(0xFF1D4ED8)),
    HomeQuickCategory("Mathematics", "Math", Color(0xFF10B981), Color(0xFF047857)),
    HomeQuickCategory("History", "History", Color(0xFFF59E0B), Color(0xFFB45309)),
    HomeQuickCategory("Geography", "Geography", Color(0xFF9333EA), Color(0xFF6D28D9)),
    HomeQuickCategory("Computer Science", "Computer", Color(0xFFEF4444), Color(0xFFB91C1C)),
    HomeQuickCategory("General Knowledge", "General\nKnowledge", Color(0xFF06B6D4), Color(0xFF0E7490))
)

@Composable
fun HomeDashboardScreen(
    profile: UserProfile,
    quizzes: List<Quiz>,
    attempts: List<QuizAttempt>,
    announcements: List<Announcement>,
    unreadNotificationsCount: Int,
    bookmarkedCount: Int,
    lastDailyBonusDate: String?,
    bonusPoints: Long,
    searchQuery: String,
    strings: AppStrings,
    onSearchQueryChange: (String) -> Unit,
    onStartQuiz: (Quiz) -> Unit,
    onStartQuickMix: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenCustomQuizStudio: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val publishedQuizzes = remember(quizzes) { quizzes.filter { it.published } }
    val dailyQuiz = remember(publishedQuizzes) {
        publishedQuizzes.firstOrNull { it.dailyChallenge } ?: publishedQuizzes.firstOrNull()
    }
    val featuredQuizzes = remember(publishedQuizzes) {
        publishedQuizzes.filter { it.featured }.take(6)
    }
    val popularQuizzes = remember(publishedQuizzes) {
        publishedQuizzes.sortedByDescending { it.playCount }.take(5)
    }
    val recentQuizIds = remember(attempts) { attempts.map { it.quizId }.distinct() }
    val recentlyPlayed = remember(publishedQuizzes, recentQuizIds) {
        recentQuizIds.mapNotNull { id -> publishedQuizzes.find { it.id == id } }.take(4)
    }
    val matchingSearch = remember(publishedQuizzes, searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else {
            val q = searchQuery.trim().lowercase()
            publishedQuizzes.filter {
                it.title.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.description.lowercase().contains(q) ||
                    it.difficultyEnum().label.lowercase().contains(q)
            }
        }
    }

    val totalDisplayPoints = profile.totalPoints + bonusPoints
    val userLevel = 1L + (totalDisplayPoints / 250L)
    val xpInLevel = (totalDisplayPoints % 250L).toFloat() / 250f
    val todayDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val isDailyClaimed = lastDailyBonusDate == todayDate

    RoyalCosmicBackground {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_dashboard_list")
        ) {
            // 1. Top Header Bar: [≡] [Quiz Pro] [🔔]
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier.testTag("home_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Open menu",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    QuizProLogoText(fontSizeSp = 23f)

                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotificationsCount > 0) {
                                    Badge {
                                        Text(
                                            text = unreadNotificationsCount.coerceAtMost(9).toString(),
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }

            // 2. Profile + XP Level Progress + Points Card
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RoyalCard(
                        onClick = onOpenProfile,
                        modifier = Modifier
                            .weight(1f)
                            .height(88.dp)
                            .testTag("home_profile_card")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp)
                        ) {
                            if (!profile.photoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = profile.photoUrl,
                                    contentDescription = "User avatar",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, RoyalGold, CircleShape)
                                )
                            } else {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(BrandPrimary, BrandSecondary)))
                                        .border(1.5.dp, RoyalGold, CircleShape)
                                ) {
                                    Text(
                                        text = profile.displayName.firstOrNull()?.uppercase() ?: "Q",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.displayName.ifBlank { "Scholar" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(3.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = RoyalGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Lvl $userLevel",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = RoyalGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "${totalDisplayPoints % 250}/250 XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { xpInLevel.coerceIn(0.06f, 1f) },
                                    color = RoyalGold,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                            }
                        }
                    }

                    RoyalCard(
                        modifier = Modifier
                            .width(106.dp)
                            .height(88.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Total points",
                                tint = RoyalGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "$totalDisplayPoints",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "Coins",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 3. Hero Banner Card ("Play Quiz • Pick Your Questions")
            if (dailyQuiz != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isRoyalDarkTheme()) Color(0xFF6D28D9) else BrandPrimary.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onStartQuiz(dailyQuiz) }
                            .testTag("daily_challenge_card")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF3B1377),
                                            Color(0xFF5B21B6),
                                            Color(0xFF4338CA)
                                        )
                                    )
                                )
                                .padding(horizontal = 18.dp, vertical = 16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                GoldenTrophyArtwork(size = 84.dp, showLaurel = true)
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        color = Color.White.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "${SeedCatalog.totalCuratedQuestionsCount}+ QUESTIONS READY",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalGold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Play Quiz & Win",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = Color(0xFFE0E7FF),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Daily: ${dailyQuiz.title} (${dailyQuiz.questionCount} Qs)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFFE0E7FF),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Daily Bonus Chest + Quick Random Mix Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isDailyClaimed) SuccessGreen.copy(alpha = 0.45f) else RoyalGold.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = !isDailyClaimed) { onClaimDailyBonus() }
                            .testTag("home_daily_bonus_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        if (isDailyClaimed) {
                                            listOf(Color(0xFF064E3B), Color(0xFF047857))
                                        } else {
                                            listOf(Color(0xFF451A03), Color(0xFF78350F))
                                        }
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = if (isDailyClaimed) Icons.Rounded.CheckCircle else Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = if (isDailyClaimed) SuccessGreen else RoyalGold,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isDailyClaimed) "Daily Claimed" else "Daily Gift +50",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isDailyClaimed) "Come back tomorrow" else "Tap to collect coins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, BrandAccent.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onStartQuickMix() }
                            .testTag("home_quick_mix_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF0C4A6E), Color(0xFF1E3A8A))
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Quick Mix",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "All 15 subjects shuffle",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFBAE6FD)
                                )
                            }
                        }
                    }
                }
            }

            // 5. Select Category 3x2 Colorful Grid + Question Count Badges
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select Category",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenCategories() }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                .testTag("home_see_all_categories")
                        ) {
                            Text(
                                text = "All 15 Subjects",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalGold,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "See all categories",
                                tint = RoyalGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    HomeTileCategories.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { tile ->
                                val meta = QuizCategories.metaFor(tile.categoryKey)
                                val qCount = SeedCatalog.questionCountForCategory(tile.categoryKey)
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(114.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { onOpenCategory(tile.categoryKey) }
                                        .testTag("home_cat_${tile.categoryKey.lowercase().replace(" ", "_")}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Brush.verticalGradient(listOf(tile.topColor, tile.bottomColor)))
                                            .padding(10.dp)
                                    ) {
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.align(Alignment.TopEnd)
                                        ) {
                                            Text(
                                                text = "$qCount Qs",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }

                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(top = 8.dp)
                                        ) {
                                            Icon(
                                                imageVector = meta.icon,
                                                contentDescription = tile.categoryKey,
                                                tint = Color.White,
                                                modifier = Modifier.size(32.dp)
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = tile.displayLabel,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search any quiz, subject, or difficulty...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandSecondary,
                        unfocusedBorderColor = RoyalCardBorder.copy(alpha = 0.7f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )
            }

            if (searchQuery.isNotBlank()) {
                item {
                    Text(
                        text = "Search Results (${matchingSearch.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (matchingSearch.isEmpty()) {
                    item {
                        RoyalCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No quizzes matched \"$searchQuery\". Try another keyword or browse Categories.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    items(matchingSearch, key = { it.id }) { quiz ->
                        QuizCard(quiz = quiz, startLabel = strings.startQuiz, onStartQuiz = onStartQuiz)
                    }
                }
            } else {
                // 7. Announcements (if any)
                if (announcements.isNotEmpty()) {
                    val latest = announcements.first()
                    item {
                        RoyalCard(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Campaign,
                                    contentDescription = null,
                                    tint = RoyalGold
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = latest.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = latest.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // 8. Streak Card & Custom Quiz Studio CTA (replaces AI Generator)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RoyalCard(
                            onClick = onOpenBookmarks,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_bookmarks_card")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Icon(
                                    imageVector = if (bookmarkedCount > 0) Icons.Rounded.Bookmark else Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = RoyalGold,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${profile.currentStreak} Day Streak",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (bookmarkedCount > 0) "$bookmarkedCount saved Qs" else "${profile.quizzesCompleted} quizzes done",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, BrandSecondary.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenCustomQuizStudio() }
                                .testTag("home_custom_studio_cta")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF1E1B4B), Color(0xFF4C1D95))
                                        )
                                    )
                                    .padding(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = RoyalGold,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Custom Quiz",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Pick Q count & topics",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFE0E7FF)
                                    )
                                }
                            }
                        }
                    }
                }

                // 9. Continue Learning
                if (recentlyPlayed.isNotEmpty()) {
                    item {
                        SectionHeaderRow(title = "Continue Learning", actionText = "All", onAction = onOpenCategories)
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(recentlyPlayed, key = { "recent_${it.id}" }) { quiz ->
                                QuizCard(
                                    quiz = quiz,
                                    startLabel = "Play",
                                    onStartQuiz = onStartQuiz,
                                    modifier = Modifier.width(280.dp)
                                )
                            }
                        }
                    }
                }

                // 10. Featured Quizzes
                if (featuredQuizzes.isNotEmpty()) {
                    item {
                        SectionHeaderRow(title = "Featured Subjects", actionText = "Explore", onAction = onOpenCategories)
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(featuredQuizzes, key = { "feat_${it.id}" }) { quiz ->
                                QuizCard(
                                    quiz = quiz,
                                    startLabel = strings.startQuiz,
                                    onStartQuiz = onStartQuiz,
                                    modifier = Modifier.width(292.dp)
                                )
                            }
                        }
                    }
                }

                // 11. Progress Chart
                item {
                    ProgressBarChart(attempts = attempts)
                }

                // 12. Popular Quizzes
                item {
                    SectionHeaderRow(title = "Popular Quizzes", actionText = "View All", onAction = onOpenCategories)
                }
                items(popularQuizzes, key = { "pop_${it.id}" }) { quiz ->
                    QuizCard(quiz = quiz, startLabel = strings.startQuiz, onStartQuiz = onStartQuiz)
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionText: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        TextButton(onClick = onAction) {
            Text(actionText, color = RoyalGold, fontWeight = FontWeight.SemiBold)
        }
    }
}
