package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Looks
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameType
import com.example.data.PlayerProfile
import com.example.data.RoundOutcome
import com.example.ui.components.ChipSelectorBar
import com.example.ui.components.EmeraldOutlinedButton
import com.example.ui.components.GameTopBar
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LcdReadoutBox
import com.example.ui.components.formatChips
import com.example.ui.theme.CardEmerald
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.HairlineEmerald
import com.example.ui.theme.HakimGold
import com.example.ui.theme.HakimGoldBright
import com.example.ui.theme.HakimGoldDeep
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LcdAmber
import com.example.ui.theme.LcdBezel
import com.example.ui.theme.LcdGlow
import com.example.ui.theme.MutedSage
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RubyCrimson
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private enum class SlotSymbol(
    val code: String,
    val label: String,
    val color: Color,
    val tripleMultiplier: Long,
    val weight: Int
) {
    SEVEN("7", "Ruby 7", RubyCrimson, 15L, 8),
    CROWN("CROWN", "Crown", HakimGoldBright, 10L, 12),
    DIAMOND("GEM", "Emerald", LcdGlow, 7L, 16),
    BAR("BAR", "Gold Bar", LcdAmber, 5L, 20),
    STAR("STAR", "Star", IvoryCream, 3L, 24),
    ORB("ORB", "Royal", Color(0xFF9C7CE8), 2L, 20)
}

private fun rollWeightedSymbol(): SlotSymbol {
    val total = SlotSymbol.entries.sumOf { it.weight }
    var target = Random.nextInt(total)
    for (s in SlotSymbol.entries) {
        if (target < s.weight) return s
        target -= s.weight
    }
    return SlotSymbol.STAR
}

@Composable
fun SlotsScreen(
    profile: PlayerProfile,
    onBack: () -> Unit,
    onRecordRound: (game: GameType, bet: Long, payout: Long, summary: String, outcome: RoundOutcome) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var selectedBet by remember { mutableStateOf(50L.coerceAtMost(profile.chips.coerceAtLeast(25L))) }
    var reels by remember { mutableStateOf(listOf(SlotSymbol.SEVEN, SlotSymbol.CROWN, SlotSymbol.DIAMOND)) }
    var spinning by remember { mutableStateOf(false) }
    var lastPayout by remember { mutableStateOf(0L) }
    var statusText by remember { mutableStateOf("Select virtual chips & pull SPIN") }
    var lastOutcome by remember { mutableStateOf<RoundOutcome?>(null) }
    var showPaytable by remember { mutableStateOf(false) }

    val effectiveBet = if (selectedBet > profile.chips && profile.chips >= 25L) {
        25L
    } else {
        selectedBet
    }
    val canSpin = !spinning && profile.chips >= effectiveBet && effectiveBet >= PlayerProfile.MIN_BET

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianEmerald),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameTopBar(
            title = "Royal Slots",
            chips = profile.chips,
            onBack = onBack,
            modifier = Modifier.widthIn(max = 640.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LcdReadoutBox(
                label = if (lastOutcome == RoundOutcome.WIN) "WINNING PAYOUT" else "LAST SPIN STATUS",
                value = when {
                    spinning -> "SPINNING..."
                    lastOutcome == RoundOutcome.WIN -> "+${formatChips(lastPayout)}"
                    else -> statusText
                },
                secondaryValue = "BET ${formatChips(effectiveBet)}",
                accentColor = when (lastOutcome) {
                    RoundOutcome.WIN -> HakimGoldBright
                    RoundOutcome.LOSS -> MutedSage
                    else -> LcdGlow
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Brass & Emerald Slot Cabinet
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = DeepEmerald,
                border = BorderStroke(
                    2.dp,
                    Brush.linearGradient(listOf(HakimGoldBright, HakimGoldDeep, HakimGold))
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "HAKIM TRIPLE REEL",
                        style = MaterialTheme.typography.labelMedium,
                        color = HakimGoldBright
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(LcdBezel)
                            .border(1.5.dp, HairlineEmerald, RoundedCornerShape(18.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        reels.forEachIndexed { index, symbol ->
                            val isWinHighlight = !spinning && lastOutcome == RoundOutcome.WIN &&
                                (reels.count { it == symbol } >= 2)
                            ReelWindow(
                                symbol = symbol,
                                highlighted = isWinHighlight,
                                spinning = spinning,
                                modifier = Modifier.weight(1f),
                                slotIndex = index
                            )
                        }
                    }

                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (lastOutcome == RoundOutcome.WIN) HakimGoldBright else MutedSage,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Bet selector
            Text(
                text = "VIRTUAL BET",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSage
            )
            ChipSelectorBar(
                selectedBet = effectiveBet,
                maxAffordable = profile.chips,
                enabled = !spinning,
                onSelectBet = { selectedBet = it }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EmeraldOutlinedButton(
                    text = "Paytable",
                    onClick = { showPaytable = true },
                    modifier = Modifier.weight(0.42f),
                    testTag = "slots_paytable_button"
                )
                GoldPrimaryButton(
                    text = if (spinning) "Spinning…" else "SPIN ${formatChips(effectiveBet)}",
                    enabled = canSpin,
                    onClick = {
                        if (!canSpin) return@GoldPrimaryButton
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        spinning = true
                        lastOutcome = null
                        statusText = "Reels in motion…"
                        val betToPlay = effectiveBet
                        scope.launch {
                            val finalR1 = rollWeightedSymbol()
                            val finalR2 = rollWeightedSymbol()
                            val finalR3 = rollWeightedSymbol()

                            repeat(8) {
                                reels = listOf(
                                    SlotSymbol.entries.random(),
                                    SlotSymbol.entries.random(),
                                    SlotSymbol.entries.random()
                                )
                                delay(75)
                            }
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            repeat(4) {
                                reels = listOf(
                                    finalR1,
                                    SlotSymbol.entries.random(),
                                    SlotSymbol.entries.random()
                                )
                                delay(85)
                            }
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            repeat(4) {
                                reels = listOf(
                                    finalR1,
                                    finalR2,
                                    SlotSymbol.entries.random()
                                )
                                delay(95)
                            }
                            reels = listOf(finalR1, finalR2, finalR3)
                            spinning = false

                            val (payout, summary, outcome) = when {
                                finalR1 == finalR2 && finalR2 == finalR3 -> {
                                    val win = betToPlay * finalR1.tripleMultiplier
                                    Triple(win, "Triple ${finalR1.label} • ${finalR1.tripleMultiplier}x", RoundOutcome.WIN)
                                }
                                finalR1 == finalR2 || finalR2 == finalR3 || finalR1 == finalR3 -> {
                                    val matched = if (finalR1 == finalR2 || finalR1 == finalR3) finalR1 else finalR2
                                    val win = (betToPlay * 3L) / 2L
                                    Triple(win, "Pair of ${matched.label} • 1.5x", RoundOutcome.WIN)
                                }
                                else -> {
                                    Triple(0L, "No match — try another spin", RoundOutcome.LOSS)
                                }
                            }
                            lastPayout = payout
                            lastOutcome = outcome
                            statusText = if (outcome == RoundOutcome.WIN) {
                                "$summary  (+${formatChips(payout)})"
                            } else {
                                summary
                            }
                            if (outcome == RoundOutcome.WIN) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            onRecordRound(GameType.SLOTS, betToPlay, payout, summary, outcome)
                        }
                    },
                    modifier = Modifier.weight(0.58f),
                    testTag = "slots_spin_button"
                )
            }

            if (profile.chips < PlayerProfile.MIN_BET) {
                Text(
                    text = "Balance is below 25 chips. Return to the Lobby to claim a free +500 virtual refill.",
                    style = MaterialTheme.typography.bodySmall,
                    color = LcdAmber,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showPaytable) {
        AlertDialog(
            onDismissRequest = { showPaytable = false },
            containerColor = CardEmerald,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = HakimGoldBright)
                    Text("Royal Slots Paytable", color = IvoryCream)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SlotSymbol.entries.forEach { sym ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("3 × ${sym.label}", color = sym.color, fontWeight = FontWeight.SemiBold)
                            Text("${sym.tripleMultiplier}x", fontFamily = JetBrainsMonoFontFamily, color = HakimGoldBright)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Any matching pair", color = MutedSage)
                        Text("1.5x", fontFamily = JetBrainsMonoFontFamily, color = LcdGlow)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPaytable = false }) {
                    Text("Got It", color = HakimGoldBright)
                }
            }
        )
    }
}

@Composable
private fun ReelWindow(
    symbol: SlotSymbol,
    highlighted: Boolean,
    spinning: Boolean,
    modifier: Modifier = Modifier,
    slotIndex: Int
) {
    val borderColor by animateColorAsState(
        targetValue = if (highlighted) HakimGoldBright else HairlineEmerald,
        label = "reelBorder$slotIndex"
    )
    val scale by animateFloatAsState(
        targetValue = if (highlighted) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.5f),
        label = "reelScale$slotIndex"
    )
    Box(
        modifier = modifier
            .height(126.dp)
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A1B15), Color(0xFF153127), Color(0xFF0A1B15))
                )
            )
            .border(if (highlighted) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            when (symbol) {
                SlotSymbol.SEVEN -> Text(
                    text = "7",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp,
                    color = if (spinning) symbol.color.copy(alpha = 0.65f) else symbol.color
                )
                SlotSymbol.CROWN -> Icon(
                    imageVector = Icons.Filled.WorkspacePremium,
                    contentDescription = symbol.label,
                    tint = if (spinning) symbol.color.copy(alpha = 0.65f) else symbol.color,
                    modifier = Modifier.size(46.dp)
                )
                SlotSymbol.DIAMOND -> Icon(
                    imageVector = Icons.Filled.Diamond,
                    contentDescription = symbol.label,
                    tint = if (spinning) symbol.color.copy(alpha = 0.65f) else symbol.color,
                    modifier = Modifier.size(44.dp)
                )
                SlotSymbol.BAR -> Surface(
                    color = LcdAmber,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "BAR",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = ObsidianEmerald,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                SlotSymbol.STAR -> Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = symbol.label,
                    tint = if (spinning) symbol.color.copy(alpha = 0.65f) else symbol.color,
                    modifier = Modifier.size(44.dp)
                )
                SlotSymbol.ORB -> Icon(
                    imageVector = Icons.Filled.Looks,
                    contentDescription = symbol.label,
                    tint = if (spinning) symbol.color.copy(alpha = 0.65f) else symbol.color,
                    modifier = Modifier.size(44.dp)
                )
            }
            Text(
                text = symbol.code,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSage.copy(alpha = 0.85f)
            )
        }
    }
}
