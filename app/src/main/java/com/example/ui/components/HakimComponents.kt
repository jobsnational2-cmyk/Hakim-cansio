package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardEmerald
import com.example.ui.theme.ChipBlue
import com.example.ui.theme.ChipPurple
import com.example.ui.theme.ElevatedEmerald
import com.example.ui.theme.HairlineEmerald
import com.example.ui.theme.HakimGold
import com.example.ui.theme.HakimGoldBright
import com.example.ui.theme.HakimGoldDeep
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LcdAmber
import com.example.ui.theme.LcdBezel
import com.example.ui.theme.LcdGlow
import com.example.ui.theme.LcdScreen
import com.example.ui.theme.MutedSage
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RubyCrimson
import java.text.NumberFormat
import java.util.Locale

fun formatChips(amount: Long): String =
    NumberFormat.getNumberInstance(Locale.US).format(amount)

@Composable
fun VirtualChipsBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = CardEmerald.copy(alpha = 0.85f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, HakimGoldDeep.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = HakimGoldBright,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "VIRTUAL CHIPS • PLAY FOR FUN",
                style = MaterialTheme.typography.labelSmall,
                color = HakimGoldBright,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Casio-inspired precision digital LCD readout inside a recessed bezel.
 */
@Composable
fun LcdReadoutBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accentColor: Color = LcdGlow,
    secondaryValue: String? = null
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(LcdBezel)
            .border(1.5.dp, HairlineEmerald, RoundedCornerShape(14.dp))
            .padding(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(LcdScreen, Color(0xFF061913))
                    )
                )
                .border(0.5.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label.uppercase(Locale.US),
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (secondaryValue != null) {
                    Text(
                        text = secondaryValue,
                        style = MaterialTheme.typography.labelSmall,
                        color = LcdAmber,
                        maxLines = 1
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 30.sp,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GameTopBar(
    title: String,
    chips: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("game_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to lobby",
                    tint = IvoryCream
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = IvoryCream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        ChipBalancePill(chips = chips)
    }
}

@Composable
fun ChipBalancePill(
    chips: Long,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = LcdScreen,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, HakimGold.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MonetizationOn,
                contentDescription = "Virtual chips balance",
                tint = HakimGoldBright,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = formatChips(chips),
                style = MaterialTheme.typography.labelLarge,
                color = HakimGoldBright,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ChipSelectorBar(
    selectedBet: Long,
    maxAffordable: Long,
    enabled: Boolean,
    onSelectBet: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val chips = listOf(25L, 50L, 100L, 250L, 500L)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        chips.forEach { value ->
            val canAfford = value <= maxAffordable
            val selected = selectedBet == value
            val chipColor = when (value) {
                25L -> MutedSage
                50L -> ChipBlue
                100L -> LcdGlow
                250L -> ChipPurple
                else -> RubyCrimson
            }
            CasinoChipButton(
                label = value.toString(),
                accentColor = chipColor,
                selected = selected,
                enabled = enabled && canAfford,
                onClick = { onSelectBet(value) }
            )
        }
        val maxPreset = minOf(maxAffordable, 1_000L).coerceAtLeast(25L)
        val isMaxSelected = selectedBet == maxPreset && maxPreset !in chips
        CasinoChipButton(
            label = "MAX",
            accentColor = HakimGoldBright,
            selected = isMaxSelected,
            enabled = enabled && maxAffordable >= 25L,
            onClick = { onSelectBet(maxPreset) }
        )
    }
}

@Composable
private fun CasinoChipButton(
    label: String,
    accentColor: Color,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> HairlineEmerald.copy(alpha = 0.4f)
            selected -> HakimGoldBright
            else -> accentColor.copy(alpha = 0.7f)
        },
        label = "chipBorder"
    )
    val bgColor = when {
        !enabled -> CardEmerald.copy(alpha = 0.4f)
        selected -> ElevatedEmerald
        else -> CardEmerald
    }
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(if (selected) 2.5.dp else 1.5.dp, borderColor, CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag("chip_button_$label"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .border(1.dp, accentColor.copy(alpha = if (enabled) 0.45f else 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = when {
                    !enabled -> MutedSage.copy(alpha = 0.45f)
                    selected -> HakimGoldBright
                    else -> IvoryCream
                },
                maxLines = 1
            )
        }
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = taggedModifier.heightIn(min = 52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = HakimGold,
            contentColor = ObsidianEmerald,
            disabledContainerColor = HairlineEmerald,
            disabledContentColor = MutedSage.copy(alpha = 0.6f)
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun EmeraldOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = taggedModifier.heightIn(min = 50.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, if (enabled) HakimGold.copy(alpha = 0.7f) else HairlineEmerald),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = HakimGoldBright,
            disabledContentColor = MutedSage.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
