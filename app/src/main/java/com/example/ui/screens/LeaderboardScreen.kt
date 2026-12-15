package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.model.LeaderboardEntry
import com.example.model.UserProfile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GoldenTrophyArtwork
import com.example.ui.components.RoyalCard
import com.example.ui.components.RoyalCosmicBackground
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BronzeMedal
import com.example.ui.theme.GoldMedal
import com.example.ui.theme.RoyalCardBorder
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurpleButton
import com.example.ui.theme.RoyalPurpleGlow
import com.example.ui.theme.SilverMedal

@Composable
fun LeaderboardScreen(
    currentUserId: String,
    profile: UserProfile,
    entries: List<LeaderboardEntry>,
    onBack: (() -> Unit)? = null
) {
    var selectedFilter by rememberSaveable { mutableIntStateOf(0) } // 0 = All Time, 1 = This Week, 2 = This Month
    if (onBack != null) {
        BackHandler { onBack() }
    }

    val nowSeconds = remember { System.currentTimeMillis() / 1000L }
    val filteredEntries = remember(entries, selectedFilter, nowSeconds) {
        when (selectedFilter) {
            1 -> entries.filter { entry ->
                val ts = entry.updatedAt?.seconds ?: nowSeconds
                nowSeconds - ts <= 7L * 24L * 3600L
            }.ifEmpty { entries }
            2 -> entries.filter { entry ->
                val ts = entry.updatedAt?.seconds ?: nowSeconds
                nowSeconds - ts <= 30L * 24L * 3600L
            }.ifEmpty { entries }
            else -> entries
        }
    }

    val myIndex = filteredEntries.indexOfFirst { it.userId == currentUserId }
    val myRankText = if (myIndex >= 0) "#${myIndex + 1}" else "#-"

    RoyalCosmicBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar matching Mockup Screen 6: [<-] Leaderboard
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("leaderboard_back_button")) {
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
                    text = "Leaderboard",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.width(48.dp))
            }

            // Segmented Pill Filter: All Time | This Week | This Month
            RoyalCard(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("All Time", "This Week", "This Month").forEachIndexed { idx, label ->
                        val active = selectedFilter == idx
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .then(
                                    if (active) {
                                        Modifier.background(
                                            Brush.horizontalGradient(listOf(RoyalPurpleGlow, RoyalPurpleButton))
                                        )
                                    } else Modifier
                                )
                                .clickable { selectedFilter = idx }
                                .padding(vertical = 10.dp)
                                .testTag("leaderboard_filter_$idx")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Ranked List
            Box(modifier = Modifier.weight(1f)) {
                if (filteredEntries.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Rounded.EmojiEvents,
                        title = "Leaderboard Warming Up",
                        subtitle = "Complete a quiz to claim the #1 spot on the global board!"
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(filteredEntries, key = { _, e -> e.userId }) { idx, entry ->
                            val rank = idx + 1
                            val isMe = entry.userId == currentUserId
                            LeaderboardRowCard(rank = rank, entry = entry, isMe = isMe)
                        }
                        item { Spacer(Modifier.height(8.dp)) }
                    }
                }
            }

            // Bottom Pinned "Your Rank #X • with Y Points" Card matching Mockup
            Surface(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, BrandSecondary.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF4C1D95), Color(0xFF7C3AED), Color(0xFF5B21B6))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    GoldenTrophyArtwork(size = 54.dp, showLaurel = true)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Your Rank",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFDDD6FE)
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = myRankText,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "with ${profile.totalPoints} Points",
                                style = MaterialTheme.typography.titleSmall,
                                color = RoyalGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRowCard(
    rank: Int,
    entry: LeaderboardEntry,
    isMe: Boolean
) {
    RoyalCard(
        borderColor = if (isMe) RoyalGold else RoyalCardBorder,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // Rank Medal (#1 Gold, #2 Silver, #3 Bronze, #4+ Plain)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.width(38.dp)
            ) {
                if (rank <= 3) {
                    val medalColor = when (rank) {
                        1 -> GoldMedal
                        2 -> SilverMedal
                        else -> BronzeMedal
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(medalColor)
                            .border(2.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                    ) {
                        Text(
                            text = "$rank",
                            color = Color(0xFF1A1000),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                } else {
                    Text(
                        text = "$rank",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            if (!entry.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = entry.avatarUrl,
                    contentDescription = entry.username,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(BrandPrimary, BrandSecondary)))
                ) {
                    Text(
                        text = entry.username.firstOrNull()?.uppercase() ?: "Q",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isMe) "${entry.username} (You)" else entry.username,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.totalPoints} Points",
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalGold,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "${entry.quizzesCompleted} quizzes",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
