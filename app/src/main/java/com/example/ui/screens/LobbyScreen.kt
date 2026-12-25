package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GameType
import com.example.data.PlayerProfile
import com.example.ui.components.LcdReadoutBox
import com.example.ui.components.VirtualChipsBadge
import com.example.ui.components.formatChips
import com.example.ui.theme.CardEmerald
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.HairlineEmerald
import com.example.ui.theme.HakimGold
import com.example.ui.theme.HakimGoldBright
import com.example.ui.theme.HakimGoldDeep
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LcdAmber
import com.example.ui.theme.LcdBezel
import com.example.ui.theme.LcdGlow
import com.example.ui.theme.LcdScreen
import com.example.ui.theme.MutedSage
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RubyCrimson

@Composable
fun LobbyScreen(
    profile: PlayerProfile,
    dailyBonusAvailable: Boolean,
    isBusy: Boolean,
    onClaimDailyBonus: () -> Unit,
    onClaimRefill: () -> Unit,
    onOpenGame: (GameType) -> Unit,
    modifier: Modifier = Modifier
) {
    val heroPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hakim_hero)
    } else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianEmerald),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Brand Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.brand_wordmark),
                        style = MaterialTheme.typography.headlineLarge,
                        color = HakimGoldBright
                    )
                    Text(
                        text = "Welcome, ${profile.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSage,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                VirtualChipsBadge()
            }

            // Atmospheric Hero Wallet Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DeepEmerald,
                border = BorderStroke(1.2.dp, HakimGoldDeep.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = R.drawable.img_hakim_hero,
                        contentDescription = "Hakim Casino lounge table",
                        placeholder = heroPainter,
                        error = heroPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to ObsidianEmerald.copy(alpha = 0.94f),
                                    0.58f to ObsidianEmerald.copy(alpha = 0.80f),
                                    1.0f to ObsidianEmerald.copy(alpha = 0.35f)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = CardEmerald.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, LcdGlow.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = LcdAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "STREAK ${profile.currentStreak}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LcdAmber
                                    )
                                }
                            }
                            Text(
                                text = "WINS ${profile.wins}/${profile.gamesPlayed}",
                                style = MaterialTheme.typography.labelSmall,
                                color = IvoryCream.copy(alpha = 0.8f)
                            )
                        }

                        LcdReadoutBox(
                            label = "DIGITAL CHIP VAULT",
                            value = formatChips(profile.chips),
                            secondaryValue = "BEST ${formatChips(profile.biggestWin)}",
                            accentColor = LcdGlow,
                            modifier = Modifier.fillMaxWidth(0.92f)
                        )
                    }
                }
            }

            // Daily Bonus or Emergency Refill Strip
            if (profile.chips < PlayerProfile.MIN_BET) {
                BonusStripCard(
                    title = "Balance Below Minimum Bet",
                    subtitle = "Top up free virtual chips to keep playing.",
                    buttonLabel = stringResource(R.string.emergency_refill_label),
                    icon = Icons.Filled.Refresh,
                    accent = LcdAmber,
                    enabled = !isBusy,
                    onClick = onClaimRefill,
                    testTag = "refill_chips_button"
                )
            } else {
                BonusStripCard(
                    title = stringResource(R.string.daily_bonus_title),
                    subtitle = if (dailyBonusAvailable) {
                        "Claim your daily +500 virtual chip grant."
                    } else {
                        "Next +500 virtual chip grant unlocks tomorrow (UTC)."
                    },
                    buttonLabel = if (dailyBonusAvailable) {
                        stringResource(R.string.daily_bonus_claim)
                    } else {
                        stringResource(R.string.daily_bonus_claimed)
                    },
                    icon = if (dailyBonusAvailable) Icons.Filled.CardGiftcard else Icons.Filled.CheckCircle,
                    accent = if (dailyBonusAvailable) HakimGoldBright else LcdGlow,
                    enabled = dailyBonusAvailable && !isBusy,
                    onClick = onClaimDailyBonus,
                    testTag = "daily_bonus_button"
                )
            }

            // Section Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Signature Tables",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryCream
                )
                Text(
                    text = "4 TABLES ONLINE",
                    style = MaterialTheme.typography.labelSmall,
                    color = LcdGlow
                )
            }

            // Responsive 2x2 Game Grid
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val useTwoColumns = maxWidth >= 320.dp
                if (useTwoColumns) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GameTableCard(
                                title = stringResource(R.string.game_slots),
                                subtitle = stringResource(R.string.game_slots_desc),
                                badge = "UP TO 15X",
                                accent = HakimGold,
                                imageRes = R.drawable.img_game_slots,
                                onClick = { onOpenGame(GameType.SLOTS) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("game_card_slots")
                            )
                            GameTableCard(
                                title = stringResource(R.string.game_blackjack),
                                subtitle = stringResource(R.string.game_blackjack_desc),
                                badge = "2.5X NATURAL",
                                accent = LcdGlow,
                                imageRes = R.drawable.img_game_blackjack,
                                onClick = { onOpenGame(GameType.BLACKJACK) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("game_card_blackjack")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GameTableCard(
                                title = stringResource(R.string.game_roulette),
                                subtitle = stringResource(R.string.game_roulette_desc),
                                badge = "UP TO 18X",
                                accent = RubyCrimson,
                                imageRes = R.drawable.img_game_roulette,
                                onClick = { onOpenGame(GameType.ROULETTE) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("game_card_roulette")
                            )
                            GameTableCard(
                                title = stringResource(R.string.game_dice),
                                subtitle = stringResource(R.string.game_dice_desc),
                                badge = "RETRO LCD",
                                accent = LcdAmber,
                                imageRes = null,
                                onClick = { onOpenGame(GameType.DICE) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("game_card_dice")
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        GameTableCard(
                            title = stringResource(R.string.game_slots),
                            subtitle = stringResource(R.string.game_slots_desc),
                            badge = "UP TO 15X",
                            accent = HakimGold,
                            imageRes = R.drawable.img_game_slots,
                            onClick = { onOpenGame(GameType.SLOTS) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        GameTableCard(
                            title = stringResource(R.string.game_blackjack),
                            subtitle = stringResource(R.string.game_blackjack_desc),
                            badge = "2.5X NATURAL",
                            accent = LcdGlow,
                            imageRes = R.drawable.img_game_blackjack,
                            onClick = { onOpenGame(GameType.BLACKJACK) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        GameTableCard(
                            title = stringResource(R.string.game_roulette),
                            subtitle = stringResource(R.string.game_roulette_desc),
                            badge = "UP TO 18X",
                            accent = RubyCrimson,
                            imageRes = R.drawable.img_game_roulette,
                            onClick = { onOpenGame(GameType.ROULETTE) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        GameTableCard(
                            title = stringResource(R.string.game_dice),
                            subtitle = stringResource(R.string.game_dice_desc),
                            badge = "RETRO LCD",
                            accent = LcdAmber,
                            imageRes = null,
                            onClick = { onOpenGame(GameType.DICE) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.virtual_chips_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MutedSage.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun BonusStripCard(
    title: String,
    subtitle: String,
    buttonLabel: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = CardEmerald,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(DeepEmerald)
                    .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = IvoryCream,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSage,
                    maxLines = 2
                )
            }
            Button(
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(testTag),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HakimGold,
                    contentColor = ObsidianEmerald,
                    disabledContainerColor = HairlineEmerald,
                    disabledContentColor = LcdGlow
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun GameTableCard(
    title: String,
    subtitle: String,
    badge: String,
    accent: Color,
    imageRes: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardEmerald,
        border = BorderStroke(1.dp, HairlineEmerald),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(LcdBezel)
            ) {
                if (imageRes != null) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(imageRes)
                    } else null
                    AsyncImage(
                        model = imageRes,
                        contentDescription = title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    RetroDiceArtwork(modifier = Modifier.fillMaxSize())
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.55f to ObsidianEmerald.copy(alpha = 0.25f),
                                1.0f to ObsidianEmerald.copy(alpha = 0.85f)
                            )
                        )
                )
                Surface(
                    color = ObsidianEmerald.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        maxLines = 1
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Open $title",
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSage,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RetroDiceArtwork(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    listOf(LcdBezel, LcdScreen, DeepEmerald)
                )
            )
    ) {
        val w = size.width
        val h = size.height
        // Subtle Casio LCD scanlines
        val lineSpacing = h / 14f
        var y = lineSpacing
        while (y < h) {
            drawLine(
                color = LcdGlow.copy(alpha = 0.06f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f
            )
            y += lineSpacing
        }
        val dieSize = minOf(w, h) * 0.42f
        val d1Left = w * 0.2f - dieSize * 0.15f
        val d1Top = h * 0.26f
        val d2Left = w * 0.52f
        val d2Top = h * 0.34f

        // Die 1 showing 5
        drawRoundRect(
            color = Color(0xFF0E3024),
            topLeft = Offset(d1Left, d1Top),
            size = Size(dieSize, dieSize),
            cornerRadius = CornerRadius(dieSize * 0.18f)
        )
        drawRoundRect(
            color = LcdGlow.copy(alpha = 0.85f),
            topLeft = Offset(d1Left, d1Top),
            size = Size(dieSize, dieSize),
            cornerRadius = CornerRadius(dieSize * 0.18f),
            style = Stroke(width = dieSize * 0.045f)
        )
        val pipR = dieSize * 0.085f
        listOf(
            Offset(0.28f, 0.28f),
            Offset(0.72f, 0.28f),
            Offset(0.5f, 0.5f),
            Offset(0.28f, 0.72f),
            Offset(0.72f, 0.72f)
        ).forEach { p ->
            drawCircle(
                color = LcdGlow,
                radius = pipR,
                center = Offset(d1Left + dieSize * p.x, d1Top + dieSize * p.y)
            )
        }

        // Die 2 showing 6 in Hakim gold
        drawRoundRect(
            color = Color(0xFF28210E),
            topLeft = Offset(d2Left, d2Top),
            size = Size(dieSize, dieSize),
            cornerRadius = CornerRadius(dieSize * 0.18f)
        )
        drawRoundRect(
            color = HakimGoldBright.copy(alpha = 0.9f),
            topLeft = Offset(d2Left, d2Top),
            size = Size(dieSize, dieSize),
            cornerRadius = CornerRadius(dieSize * 0.18f),
            style = Stroke(width = dieSize * 0.045f)
        )
        listOf(
            Offset(0.3f, 0.24f),
            Offset(0.7f, 0.24f),
            Offset(0.3f, 0.5f),
            Offset(0.7f, 0.5f),
            Offset(0.3f, 0.76f),
            Offset(0.7f, 0.76f)
        ).forEach { p ->
            drawCircle(
                color = HakimGoldBright,
                radius = pipR,
                center = Offset(d2Left + dieSize * p.x, d2Top + dieSize * p.y)
            )
        }
    }
}
