package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppSettings
import com.example.model.AchievementsCatalog
import com.example.model.UserProfile
import com.example.ui.components.GiftRewardArtwork
import com.example.ui.components.RoyalCard
import com.example.ui.components.RoyalCosmicBackground
import com.example.ui.components.RoyalGradientButton
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SuccessGreen

private data class RedeemablePerk(
    val id: String,
    val title: String,
    val costPoints: Long,
    val icon: ImageVector,
    val iconTint: Color
)

private val ScholarPerks = listOf(
    RedeemablePerk("gift_pack", "Scholar Gift Pack", 500L, Icons.Rounded.CardGiftcard, Color(0xFFEF4444)),
    RedeemablePerk("premium_badge", "Premium Badge", 1000L, Icons.Rounded.Diamond, Color(0xFF38BDF8)),
    RedeemablePerk("vip_access", "VIP Scholar Crown", 2000L, Icons.Rounded.WorkspacePremium, RoyalGold)
)

@Composable
fun RewardsScreen(
    profile: UserProfile,
    settings: AppSettings,
    onRedeemReward: (id: String, costPoints: Long, title: String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler { onBack() }
    }

    val availablePoints = (profile.totalPoints + settings.bonusPoints - settings.spentRewardPoints).coerceAtLeast(0L)

    RoyalCosmicBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar matching Mockup Screen 7: [<-] Rewards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("rewards_back_button")) {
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
                    text = "Rewards",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.width(48.dp))
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. Hero Banner Card: Gift Box + "Collect Points & Unlock Rewards"
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, BrandSecondary.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF4C1D95), Color(0xFF6D28D9), Color(0xFF312E81))
                                    )
                                )
                                .padding(horizontal = 20.dp, vertical = 20.dp)
                        ) {
                            GiftRewardArtwork()
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Collect Points &\nUnlock Rewards",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // 2. Your Points Card
                item {
                    RoyalCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                        ) {
                            Text(
                                text = "Your Points",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = RoyalGold,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "$availablePoints",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // 3. Redeem Rewards Section
                item {
                    Text(
                        text = "Redeem Rewards",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(ScholarPerks, key = { it.id }) { perk ->
                    val unlocked = perk.id in settings.redeemedRewards
                    val canAfford = availablePoints >= perk.costPoints

                    RoyalCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(perk.iconTint.copy(alpha = 0.16f))
                            ) {
                                Icon(
                                    imageVector = perk.icon,
                                    contentDescription = perk.title,
                                    tint = perk.iconTint,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = perk.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${perk.costPoints} Points",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            if (unlocked) {
                                Surface(
                                    color = SuccessGreen.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Unlocked",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SuccessGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            } else {
                                RoyalGradientButton(
                                    onClick = { onRedeemReward(perk.id, perk.costPoints, perk.title) },
                                    enabled = canAfford,
                                    height = 38.dp,
                                    modifier = Modifier.testTag("redeem_${perk.id}")
                                ) {
                                    Text(
                                        text = "Redeem",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Unlockable Scholar Achievements (6 Milestones)
                item {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Achievement Badges (${profile.unlockedAchievements.size}/6)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(AchievementsCatalog.ALL, key = { it.id }) { badge ->
                    val unlocked = badge.id in profile.unlockedAchievements
                    val currentProgress = when (badge.id) {
                        "first_quiz" -> profile.quizzesCompleted.toInt()
                        "quiz_master" -> profile.totalPoints.toInt()
                        "perfect_score" -> profile.bestScore.toInt()
                        "ten_quizzes" -> profile.quizzesCompleted.toInt()
                        "seven_day_streak" -> profile.longestStreak.toInt()
                        else -> if (unlocked) badge.targetProgress else profile.bestScore.toInt()
                    }
                    val fraction = (currentProgress.toFloat() / badge.targetProgress.coerceAtLeast(1)).coerceIn(0f, 1f)

                    RoyalCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (unlocked) RoyalGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Icon(
                                    imageVector = if (unlocked) Icons.Rounded.Verified else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (unlocked) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = badge.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (unlocked) "Earned" else "$currentProgress/${badge.targetProgress}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (unlocked) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = badge.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { if (unlocked) 1f else fraction },
                                    color = if (unlocked) SuccessGreen else BrandAccent,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(10.dp)) }
            }
        }
    }
}
