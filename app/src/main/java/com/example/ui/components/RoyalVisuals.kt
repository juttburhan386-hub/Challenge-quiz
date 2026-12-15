package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.RoyalCardBorder
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldDeep
import com.example.ui.theme.RoyalMidnightBg
import com.example.ui.theme.RoyalMidnightBgBottom
import com.example.ui.theme.RoyalPurpleButton
import com.example.ui.theme.RoyalPurpleGlow

@Composable
fun isRoyalDarkTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.35f

@Composable
fun RoyalCosmicBackground(
    showFloatingMarks: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val dark = isRoyalDarkTheme()
    val bgBrush = if (dark) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF0A0629),
                RoyalMidnightBg,
                RoyalMidnightBgBottom
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xFFF5F3FF),
                MaterialTheme.colorScheme.background,
                Color(0xFFEDE9FE)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        if (dark) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x457C3AED), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.16f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.16f),
                    radius = size.width * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x284F46E5), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.78f),
                        radius = size.width * 0.55f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.78f),
                    radius = size.width * 0.55f
                )
                if (showFloatingMarks) {
                    val dots = listOf(
                        Offset(size.width * 0.14f, size.height * 0.12f) to 4f,
                        Offset(size.width * 0.86f, size.height * 0.18f) to 3.5f,
                        Offset(size.width * 0.12f, size.height * 0.38f) to 3f,
                        Offset(size.width * 0.88f, size.height * 0.42f) to 4f,
                        Offset(size.width * 0.22f, size.height * 0.76f) to 3f,
                        Offset(size.width * 0.80f, size.height * 0.80f) to 3.5f
                    )
                    dots.forEach { (center, r) ->
                        drawCircle(color = Color(0x66A78BFA), radius = r, center = center)
                    }
                }
            }
        }
        content()
    }
}

@Composable
fun QuizProLogoText(
    fontSizeSp: Float = 22f,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.onBackground
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.ExtraBold)) {
                append("Quiz ")
            }
            withStyle(SpanStyle(color = RoyalGold, fontWeight = FontWeight.ExtraBold)) {
                append("Pro")
            }
        },
        fontSize = fontSizeSp.sp,
        letterSpacing = (-0.5).sp,
        modifier = modifier
    )
}

@Composable
fun RoyalCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(18.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = if (isRoyalDarkTheme()) RoyalCardBorder else MaterialTheme.colorScheme.outlineVariant,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val baseMod = modifier
        .clip(shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Surface(
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = baseMod
    ) {
        Box(content = content)
    }
}

@Composable
fun RoyalGradientButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isGold: Boolean = false,
    height: Dp = 52.dp,
    content: @Composable RowScope.() -> Unit
) {
    val brush = if (!enabled) {
        Brush.horizontalGradient(listOf(Color(0xFF4B5563), Color(0xFF374151)))
    } else if (isGold) {
        Brush.horizontalGradient(listOf(RoyalGold, RoyalGoldDeep))
    } else {
        Brush.horizontalGradient(listOf(RoyalPurpleGlow, RoyalPurpleButton))
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = if (isGold) Color(0xFF1A1000) else Color.White
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier.height(height)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(brush, RoundedCornerShape(26.dp))
                .padding(horizontal = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

@Composable
fun BrainCapHeroArtwork(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(164.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Outer radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x708B5CF6), Color(0x2806B6D4), Color.Transparent)
                ),
                radius = size.minDimension * 0.48f
            )
            // Left brain hemisphere (Electric Blue-Cyan)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF38BDF8), Color(0xFF2563EB))
                ),
                radius = size.minDimension * 0.22f,
                center = Offset(size.width * 0.37f, size.height * 0.57f)
            )
            // Right brain hemisphere (Neon Pink-Rose)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFF472B6), Color(0xFFEC4899))
                ),
                radius = size.minDimension * 0.22f,
                center = Offset(size.width * 0.63f, size.height * 0.57f)
            )
            // Brain folds highlights
            drawArc(
                color = Color.White.copy(alpha = 0.45f),
                startAngle = 140f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(size.width * 0.22f, size.height * 0.43f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.24f, size.height * 0.22f),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = Color.White.copy(alpha = 0.45f),
                startAngle = -50f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(size.width * 0.54f, size.height * 0.43f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.24f, size.height * 0.22f),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )
            // Graduation cap diamond top
            val capPath = Path().apply {
                moveTo(size.width * 0.5f, size.height * 0.14f)
                lineTo(size.width * 0.84f, size.height * 0.30f)
                lineTo(size.width * 0.5f, size.height * 0.43f)
                lineTo(size.width * 0.16f, size.height * 0.30f)
                close()
            }
            drawPath(
                path = capPath,
                brush = Brush.linearGradient(listOf(Color(0xFF312E81), Color(0xFF1E1B4B)))
            )
            drawPath(
                path = capPath,
                color = Color(0xFF818CF8),
                style = Stroke(width = 2.dp.toPx())
            )
            // Golden tassel
            drawLine(
                color = RoyalGold,
                start = Offset(size.width * 0.72f, size.height * 0.34f),
                end = Offset(size.width * 0.77f, size.height * 0.52f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = RoyalGold,
                radius = 5.dp.toPx(),
                center = Offset(size.width * 0.77f, size.height * 0.54f)
            )
        }
        // Subtle ? sparkles matching the welcome screen
        Text(
            text = "?",
            color = Color(0xFFC084FC),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 8.dp, top = 16.dp)
        )
        Text(
            text = "?",
            color = Color(0xFF38BDF8),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 6.dp, top = 4.dp)
        )
    }
}

@Composable
fun GoldenTrophyArtwork(
    size: Dp = 92.dp,
    showLaurel: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x55FBBF24), Color.Transparent)
                ),
                radius = this.size.minDimension * 0.52f
            )
            if (showLaurel) {
                drawArc(
                    color = RoyalGold.copy(alpha = 0.7f),
                    startAngle = 115f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(this.size.width * 0.08f, this.size.height * 0.16f),
                    size = androidx.compose.ui.geometry.Size(this.size.width * 0.84f, this.size.height * 0.72f),
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = RoyalGold.copy(alpha = 0.7f),
                    startAngle = -45f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(this.size.width * 0.08f, this.size.height * 0.16f),
                    size = androidx.compose.ui.geometry.Size(this.size.width * 0.84f, this.size.height * 0.72f),
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size * 0.66f)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFFFDE68A), RoyalGold, RoyalGoldDeep)))
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = Color(0xFF451A03),
                modifier = Modifier.size(size * 0.40f)
            )
        }
    }
}

@Composable
fun GiftRewardArtwork(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(86.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0x66FBBF24), Color.Transparent)),
                radius = size.minDimension * 0.5f
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFDC2626))))
                .border(2.dp, RoyalGold, RoundedCornerShape(18.dp))
        ) {
            Icon(
                imageVector = Icons.Rounded.CardGiftcard,
                contentDescription = null,
                tint = RoyalGold,
                modifier = Modifier.size(36.dp)
            )
        }
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = RoyalGold,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(18.dp)
        )
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = Color(0xFFFDE68A),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(16.dp)
        )
    }
}

@Composable
fun CosmicQuizBanner(
    categoryName: String,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(118.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF04071D), Color(0xFF0E1D56), Color(0xFF1F1257))
                )
            )
            .border(1.dp, RoyalCardBorder, RoundedCornerShape(20.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x8038BDF8), Color(0x402563EB), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.52f),
                    radius = size.height * 0.62f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.52f),
                radius = size.height * 0.62f
            )
            listOf(
                Offset(size.width * 0.12f, size.height * 0.24f),
                Offset(size.width * 0.24f, size.height * 0.72f),
                Offset(size.width * 0.78f, size.height * 0.28f),
                Offset(size.width * 0.88f, size.height * 0.68f)
            ).forEach { pt ->
                drawCircle(color = Color.White.copy(alpha = 0.55f), radius = 2.5f, center = pt)
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8), Color(0xFF0F172A))))
                    .border(1.5.dp, Color(0xFF7DD3FC).copy(alpha = 0.7f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Public,
                    contentDescription = null,
                    tint = Color(0xFFE0F2FE),
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = categoryName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF38BDF8),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = RoyalGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Focus Mode Active",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
