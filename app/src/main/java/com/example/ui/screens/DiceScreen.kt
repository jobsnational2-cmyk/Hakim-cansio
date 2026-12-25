package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameType
import com.example.data.PlayerProfile
import com.example.data.RoundOutcome
import com.example.ui.components.ChipSelectorBar
import com.example.ui.components.GameTopBar
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LcdReadoutBox
import com.example.ui.components.formatChips
import com.example.ui.theme.CardEmerald
import com.example.ui.theme.HairlineEmerald
import com.example.ui.theme.HakimGoldBright
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LcdAmber
import com.example.ui.theme.LcdBezel
import com.example.ui.theme.LcdGlow
import com.example.ui.theme.LcdScreen
import com.example.ui.theme.MutedSage
import com.example.ui.theme.ObsidianEmerald
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private enum class DiceCall(val label: String, val rangeHint: String, val multiplier: Long) {
    UNDER_7("UNDER 7", "2–6  •  2x", 2L),
    EXACT_7("LUCKY 7", "7  •  4x", 4L),
    OVER_7("OVER 7", "8–12  •  2x", 2L),
    DOUBLES("DOUBLES", "PAIR  •  5x", 5L)
}

@Composable
fun DiceScreen(
    profile: PlayerProfile,
    onBack: () -> Unit,
    onRecordRound: (game: GameType, bet: Long, payout: Long, summary: String, outcome: RoundOutcome) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var selectedBet by remember { mutableStateOf(50L.coerceAtMost(profile.chips.coerceAtLeast(25L))) }
    var selectedCall by remember { mutableStateOf(DiceCall.OVER_7) }
    var die1 by remember { mutableIntStateOf(4) }
    var die2 by remember { mutableIntStateOf(5) }
    var rolling by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Choose your LCD call & roll") }
    var lastOutcome by remember { mutableStateOf<RoundOutcome?>(null) }

    val effectiveBet = if (selectedBet > profile.chips && profile.chips >= 25L) 25L else selectedBet
    val canRoll = !rolling && profile.chips >= effectiveBet && effectiveBet >= PlayerProfile.MIN_BET
    val total = die1 + die2
    val tilt1 by animateFloatAsState(
        targetValue = if (rolling) -10f else 0f,
        animationSpec = spring(dampingRatio = 0.45f),
        label = "die1Tilt"
    )
    val tilt2 by animateFloatAsState(
        targetValue = if (rolling) 10f else 0f,
        animationSpec = spring(dampingRatio = 0.45f),
        label = "die2Tilt"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianEmerald),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameTopBar(
            title = "Hi-Lo Dice",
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
                label = "DIGITAL DICE ENGINE • HK-770",
                value = if (rolling) "ROLLING..." else statusText,
                secondaryValue = "SUM $total",
                accentColor = if (lastOutcome == RoundOutcome.WIN) HakimGoldBright else LcdGlow,
                modifier = Modifier.fillMaxWidth()
            )

            // Retro Casio-inspired Dual LCD Bezel
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = LcdBezel,
                border = BorderStroke(2.dp, HairlineEmerald),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(listOf(LcdScreen, Color(0xFF061B14)))
                        )
                        .border(1.dp, LcdGlow.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                        .padding(vertical = 24.dp, horizontal = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "MODE: ${selectedCall.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LcdGlow.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "PAY ${selectedCall.multiplier}X",
                            style = MaterialTheme.typography.labelSmall,
                            color = LcdAmber
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LcdDieView(
                            value = die1,
                            color = LcdGlow,
                            modifier = Modifier
                                .size(104.dp)
                                .rotate(tilt1)
                        )
                        LcdDieView(
                            value = die2,
                            color = HakimGoldBright,
                            modifier = Modifier
                                .size(104.dp)
                                .rotate(tilt2)
                        )
                    }

                    Text(
                        text = "TOTAL  $total${if (die1 == die2) "  •  DOUBLES!" else ""}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = if (die1 == die2) LcdAmber else LcdGlow
                    )
                }
            }

            // Prediction Grid
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    listOf(DiceCall.UNDER_7, DiceCall.OVER_7),
                    listOf(DiceCall.EXACT_7, DiceCall.DOUBLES)
                ).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { call ->
                            val selected = selectedCall == call
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) Color(0xFF28210E) else CardEmerald,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) HakimGoldBright else HairlineEmerald
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 58.dp)
                                    .clickable(enabled = !rolling) { selectedCall = call }
                                    .testTag("dice_call_${call.name}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = call.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) HakimGoldBright else IvoryCream,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = call.rangeHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) LcdAmber else MutedSage
                                    )
                                }
                            }
                        }
                    }
                }
            }

            ChipSelectorBar(
                selectedBet = effectiveBet,
                maxAffordable = profile.chips,
                enabled = !rolling,
                onSelectBet = { selectedBet = it }
            )

            GoldPrimaryButton(
                text = if (rolling) "Rolling…" else "ROLL ${formatChips(effectiveBet)}",
                enabled = canRoll,
                onClick = {
                    if (!canRoll) return@GoldPrimaryButton
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    rolling = true
                    lastOutcome = null
                    val wager = effectiveBet
                    val call = selectedCall
                    scope.launch {
                        repeat(10) {
                            die1 = Random.nextInt(1, 7)
                            die2 = Random.nextInt(1, 7)
                            delay(65)
                        }
                        val final1 = Random.nextInt(1, 7)
                        val final2 = Random.nextInt(1, 7)
                        die1 = final1
                        die2 = final2
                        rolling = false

                        val sum = final1 + final2
                        val won = when (call) {
                            DiceCall.UNDER_7 -> sum < 7
                            DiceCall.EXACT_7 -> sum == 7
                            DiceCall.OVER_7 -> sum > 7
                            DiceCall.DOUBLES -> final1 == final2
                        }
                        val payout = if (won) wager * call.multiplier else 0L
                        val outcome = if (won) RoundOutcome.WIN else RoundOutcome.LOSS
                        val summary = if (won) {
                            "Rolled $final1+$final2=$sum • Won +${formatChips(payout)}"
                        } else {
                            "Rolled $final1+$final2=$sum • Missed ${call.label}"
                        }
                        statusText = summary
                        lastOutcome = outcome
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRecordRound(GameType.DICE, wager, payout, summary, outcome)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "dice_roll_button"
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun LcdDieView(
    value: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val s = minOf(size.width, size.height)
        drawRoundRect(
            color = color.copy(alpha = 0.08f),
            topLeft = Offset.Zero,
            size = Size(s, s),
            cornerRadius = CornerRadius(s * 0.18f)
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(2f, 2f),
            size = Size(s - 4f, s - 4f),
            cornerRadius = CornerRadius(s * 0.18f),
            style = Stroke(width = s * 0.045f)
        )
        val r = s * 0.09f
        val pips = when (value) {
            1 -> listOf(Offset(0.5f, 0.5f))
            2 -> listOf(Offset(0.28f, 0.28f), Offset(0.72f, 0.72f))
            3 -> listOf(Offset(0.28f, 0.28f), Offset(0.5f, 0.5f), Offset(0.72f, 0.72f))
            4 -> listOf(Offset(0.28f, 0.28f), Offset(0.72f, 0.28f), Offset(0.28f, 0.72f), Offset(0.72f, 0.72f))
            5 -> listOf(Offset(0.28f, 0.28f), Offset(0.72f, 0.28f), Offset(0.5f, 0.5f), Offset(0.28f, 0.72f), Offset(0.72f, 0.72f))
            else -> listOf(
                Offset(0.3f, 0.24f), Offset(0.7f, 0.24f),
                Offset(0.3f, 0.5f), Offset(0.7f, 0.5f),
                Offset(0.3f, 0.76f), Offset(0.7f, 0.76f)
            )
        }
        pips.forEach { p ->
            drawCircle(
                color = color,
                radius = r,
                center = Offset(s * p.x, s * p.y)
            )
        }
    }
}
