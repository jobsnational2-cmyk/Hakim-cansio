package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.HairlineEmerald
import com.example.ui.theme.HakimGold
import com.example.ui.theme.HakimGoldBright
import com.example.ui.theme.HakimGoldDeep
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LcdGlow
import com.example.ui.theme.MutedSage
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.TableFelt
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val WHEEL_NUMBERS = listOf(
    0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13, 36, 11, 30, 8, 23, 10,
    5, 24, 16, 33, 1, 20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26
)

private val RED_NUMBERS = setOf(1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36)

private enum class RouletteBet(val label: String, val payoutText: String, val multiplier: Long) {
    RED("RED", "2x", 2L),
    BLACK("BLACK", "2x", 2L),
    EVEN("EVEN", "2x", 2L),
    ODD("ODD", "2x", 2L),
    LOW("1–18", "2x", 2L),
    HIGH("19–36", "2x", 2L),
    LUCKY7("7", "18x", 18L),
    ZERO("ZERO", "14x", 14L)
}

private fun pocketColor(number: Int): Color = when {
    number == 0 -> Color(0xFF1A7F4C)
    number in RED_NUMBERS -> RubyCrimson
    else -> Color(0xFF141D1A)
}

private fun isWinningRouletteBet(bet: RouletteBet, number: Int): Boolean = when (bet) {
    RouletteBet.RED -> number in RED_NUMBERS
    RouletteBet.BLACK -> number != 0 && number !in RED_NUMBERS
    RouletteBet.EVEN -> number != 0 && number % 2 == 0
    RouletteBet.ODD -> number % 2 == 1
    RouletteBet.LOW -> number in 1..18
    RouletteBet.HIGH -> number in 19..36
    RouletteBet.LUCKY7 -> number == 7
    RouletteBet.ZERO -> number == 0
}

@Composable
fun RouletteScreen(
    profile: PlayerProfile,
    onBack: () -> Unit,
    onRecordRound: (game: GameType, bet: Long, payout: Long, summary: String, outcome: RoundOutcome) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var selectedBetAmount by remember { mutableStateOf(50L.coerceAtMost(profile.chips.coerceAtLeast(25L))) }
    var selectedPick by remember { mutableStateOf(RouletteBet.RED) }
    var wheelAngle = remember { Animatable(0f) }
    var spinning by remember { mutableStateOf(false) }
    var lastLanded by remember { mutableStateOf<Int?>(null) }
    var recentNumbers by remember { mutableStateOf(listOf(17, 0, 24, 9, 32)) }
    var statusText by remember { mutableStateOf("Pick a board bet and spin the wheel") }
    var lastOutcome by remember { mutableStateOf<RoundOutcome?>(null) }

    val effectiveBet = if (selectedBetAmount > profile.chips && profile.chips >= 25L) 25L else selectedBetAmount
    val canSpin = !spinning && profile.chips >= effectiveBet && effectiveBet >= PlayerProfile.MIN_BET

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianEmerald),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameTopBar(
            title = "Roulette Wheel",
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LcdReadoutBox(
                label = "WHEEL RESULT",
                value = if (spinning) "ROLLING..." else statusText,
                secondaryValue = "${selectedPick.label} • ${selectedPick.payoutText}",
                accentColor = if (lastOutcome == RoundOutcome.WIN) HakimGoldBright else LcdGlow,
                modifier = Modifier.fillMaxWidth()
            )

            // Wheel Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .widthIn(max = 280.dp)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val diameter = minOf(size.width, size.height)
                    val radius = diameter / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val sliceAngle = 360f / WHEEL_NUMBERS.size

                    // Outer brass rim
                    drawCircle(
                        color = Color(0xFF2B210E),
                        radius = radius,
                        center = center
                    )
                    drawCircle(
                        color = HakimGold,
                        radius = radius * 0.96f,
                        center = center,
                        style = Stroke(width = radius * 0.055f)
                    )

                    // Spinning pockets
                    rotate(degrees = wheelAngle.value, pivot = center) {
                        val pocketRadius = radius * 0.88f
                        WHEEL_NUMBERS.forEachIndexed { idx, number ->
                            val startAngle = idx * sliceAngle - 90f - sliceAngle / 2f
                            drawArc(
                                color = pocketColor(number),
                                startAngle = startAngle,
                                sweepAngle = sliceAngle,
                                useCenter = true,
                                topLeft = Offset(center.x - pocketRadius, center.y - pocketRadius),
                                size = Size(pocketRadius * 2f, pocketRadius * 2f)
                            )
                            drawArc(
                                color = HakimGold.copy(alpha = 0.45f),
                                startAngle = startAngle,
                                sweepAngle = sliceAngle,
                                useCenter = true,
                                topLeft = Offset(center.x - pocketRadius, center.y - pocketRadius),
                                size = Size(pocketRadius * 2f, pocketRadius * 2f),
                                style = Stroke(width = 1.5f)
                            )
                        }
                        // Inner wheel ring
                        drawCircle(
                            color = DeepEmerald,
                            radius = radius * 0.56f,
                            center = center
                        )
                        drawCircle(
                            color = HakimGoldBright.copy(alpha = 0.8f),
                            radius = radius * 0.56f,
                            center = center,
                            style = Stroke(width = 3f)
                        )
                        // Brass cross turret
                        for (k in 0 until 4) {
                            val angleRad = Math.toRadians((k * 45.0))
                            val dx = (cos(angleRad) * radius * 0.42f).toFloat()
                            val dy = (sin(angleRad) * radius * 0.42f).toFloat()
                            drawLine(
                                color = HakimGold,
                                start = Offset(center.x - dx, center.y - dy),
                                end = Offset(center.x + dx, center.y + dy),
                                strokeWidth = 5f
                            )
                        }
                    }

                    // Pointer & ivory ball at top 12 o'clock
                    val pointerPath = Path().apply {
                        moveTo(center.x, center.y - radius * 0.78f)
                        lineTo(center.x - radius * 0.08f, center.y - radius * 0.99f)
                        lineTo(center.x + radius * 0.08f, center.y - radius * 0.99f)
                        close()
                    }
                    drawPath(pointerPath, color = HakimGoldBright)
                    drawCircle(
                        color = IvoryCream,
                        radius = radius * 0.055f,
                        center = Offset(center.x, center.y - radius * 0.72f)
                    )
                }

                // Center readout
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = lastLanded?.toString() ?: "—",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        color = HakimGoldBright
                    )
                    Text(
                        text = when {
                            lastLanded == null -> "READY"
                            lastLanded == 0 -> "GREEN"
                            lastLanded in RED_NUMBERS -> "RED"
                            else -> "BLACK"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSage
                    )
                }
            }

            // Recent spins strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RECENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSage
                )
                recentNumbers.forEach { n ->
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(pocketColor(n))
                            .border(1.dp, HakimGold.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = n.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = IvoryCream,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Prediction Grid
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val rows = listOf(
                    listOf(RouletteBet.RED, RouletteBet.BLACK, RouletteBet.EVEN, RouletteBet.ODD),
                    listOf(RouletteBet.LOW, RouletteBet.HIGH, RouletteBet.LUCKY7, RouletteBet.ZERO)
                )
                rows.forEach { rowBets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowBets.forEach { bet ->
                            val selected = selectedPick == bet
                            val baseColor = when (bet) {
                                RouletteBet.RED -> RubyCrimson.copy(alpha = if (selected) 0.9f else 0.35f)
                                RouletteBet.BLACK -> Color(0xFF141D1A)
                                RouletteBet.ZERO -> TableFelt
                                else -> CardEmerald
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = baseColor,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) HakimGoldBright else HairlineEmerald
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .clickable(enabled = !spinning) { selectedPick = bet }
                                    .testTag("roulette_bet_${bet.name}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = bet.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) HakimGoldBright else IvoryCream,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = bet.payoutText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSage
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
                enabled = !spinning,
                onSelectBet = { selectedBetAmount = it }
            )

            GoldPrimaryButton(
                text = if (spinning) "Spinning…" else "SPIN ${formatChips(effectiveBet)} ON ${selectedPick.label}",
                enabled = canSpin,
                onClick = {
                    if (!canSpin) return@GoldPrimaryButton
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    spinning = true
                    lastOutcome = null
                    val wager = effectiveBet
                    val pick = selectedPick
                    val winningIndex = Random.nextInt(WHEEL_NUMBERS.size)
                    val winningNumber = WHEEL_NUMBERS[winningIndex]
                    val sliceAngle = 360f / WHEEL_NUMBERS.size
                    val targetMod = ((360f - (winningIndex * sliceAngle)) % 360f + 360f) % 360f
                    val currentBase = wheelAngle.value - (wheelAngle.value % 360f)
                    val destination = currentBase + 360f * 5f + targetMod

                    scope.launch {
                        wheelAngle.animateTo(
                            targetValue = destination,
                            animationSpec = tween(
                                durationMillis = 2600,
                                easing = CubicBezierEasing(0.15f, 0.85f, 0.25f, 1.0f)
                            )
                        )
                        spinning = false
                        lastLanded = winningNumber
                        recentNumbers = (listOf(winningNumber) + recentNumbers).take(8)

                        val won = isWinningRouletteBet(pick, winningNumber)
                        val colorLabel = when {
                            winningNumber == 0 -> "Green"
                            winningNumber in RED_NUMBERS -> "Red"
                            else -> "Black"
                        }
                        val payout = if (won) wager * pick.multiplier else 0L
                        val outcome = if (won) RoundOutcome.WIN else RoundOutcome.LOSS
                        val summary = if (won) {
                            "$colorLabel $winningNumber • Won +${formatChips(payout)}"
                        } else {
                            "$colorLabel $winningNumber • Missed ${pick.label}"
                        }
                        statusText = summary
                        lastOutcome = outcome
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRecordRound(GameType.ROULETTE, wager, payout, summary, outcome)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "roulette_spin_button"
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
