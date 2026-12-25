package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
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
import com.example.ui.theme.HakimGold
import com.example.ui.theme.HakimGoldBright
import com.example.ui.theme.HakimGoldDeep
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LcdAmber
import com.example.ui.theme.LcdGlow
import com.example.ui.theme.MutedSage
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.TableFelt
import com.example.ui.theme.TableFeltLight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class PlayingCard(val rank: String, val suit: String, val value: Int) {
    val redSuit: Boolean get() = suit == "♥" || suit == "♦"
}

private enum class BlackjackPhase { IDLE, PLAYER_TURN, DEALER_TURN, FINISHED }

private fun buildShuffledDeck(): MutableList<PlayingCard> {
    val suits = listOf("♠", "♥", "♦", "♣")
    val ranks = listOf(
        "A" to 11, "2" to 2, "3" to 3, "4" to 4, "5" to 5,
        "6" to 6, "7" to 7, "8" to 8, "9" to 9, "10" to 10,
        "J" to 10, "Q" to 10, "K" to 10
    )
    return suits.flatMap { suit -> ranks.map { (r, v) -> PlayingCard(r, suit, v) } }
        .shuffled()
        .toMutableList()
}

private fun handScore(cards: List<PlayingCard>): Int {
    var total = cards.sumOf { it.value }
    var aces = cards.count { it.rank == "A" }
    while (total > 21 && aces > 0) {
        total -= 10
        aces--
    }
    return total
}

@Composable
fun BlackjackScreen(
    profile: PlayerProfile,
    onBack: () -> Unit,
    onRecordRound: (game: GameType, bet: Long, payout: Long, summary: String, outcome: RoundOutcome) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var selectedBet by remember { mutableStateOf(50L.coerceAtMost(profile.chips.coerceAtLeast(25L))) }
    var activeBet by remember { mutableStateOf(0L) }
    var deck by remember { mutableStateOf(buildShuffledDeck()) }
    var playerHand by remember { mutableStateOf<List<PlayingCard>>(emptyList()) }
    var dealerHand by remember { mutableStateOf<List<PlayingCard>>(emptyList()) }
    var phase by remember { mutableStateOf(BlackjackPhase.IDLE) }
    var statusText by remember { mutableStateOf("Place virtual chips and tap DEAL") }
    var lastOutcome by remember { mutableStateOf<RoundOutcome?>(null) }

    val effectiveBet = if (selectedBet > profile.chips && profile.chips >= 25L) 25L else selectedBet
    val playerScore = handScore(playerHand)
    val dealerScore = if (phase == BlackjackPhase.PLAYER_TURN && dealerHand.isNotEmpty()) {
        dealerHand.first().value
    } else {
        handScore(dealerHand)
    }

    fun finishRound(payout: Long, summary: String, outcome: RoundOutcome, wager: Long) {
        phase = BlackjackPhase.FINISHED
        lastOutcome = outcome
        statusText = summary
        onRecordRound(GameType.BLACKJACK, wager, payout, summary, outcome)
    }

    fun runDealerTurn(currentBet: Long, currentPlayerHand: List<PlayingCard>, initialDealer: List<PlayingCard>, currentDeck: MutableList<PlayingCard>) {
        phase = BlackjackPhase.DEALER_TURN
        statusText = "Dealer revealing…"
        scope.launch {
            var dHand = initialDealer
            delay(400)
            while (handScore(dHand) < 17) {
                if (currentDeck.isEmpty()) currentDeck.addAll(buildShuffledDeck())
                dHand = dHand + currentDeck.removeAt(0)
                dealerHand = dHand
                delay(420)
            }
            val pTotal = handScore(currentPlayerHand)
            val dTotal = handScore(dHand)
            when {
                dTotal > 21 -> finishRound(currentBet * 2L, "Dealer busts ($dTotal)! You win", RoundOutcome.WIN, currentBet)
                pTotal > dTotal -> finishRound(currentBet * 2L, "You win $pTotal vs $dTotal", RoundOutcome.WIN, currentBet)
                pTotal < dTotal -> finishRound(0L, "Dealer wins $dTotal vs $pTotal", RoundOutcome.LOSS, currentBet)
                else -> finishRound(currentBet, "Push at $pTotal — bet returned", RoundOutcome.PUSH, currentBet)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianEmerald),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameTopBar(
            title = "Blackjack 21",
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
                label = "TABLE STATUS",
                value = statusText,
                secondaryValue = if (activeBet > 0L && phase != BlackjackPhase.IDLE && phase != BlackjackPhase.FINISHED) {
                    "IN PLAY ${formatChips(activeBet)}"
                } else {
                    "BET ${formatChips(effectiveBet)}"
                },
                accentColor = when (lastOutcome) {
                    RoundOutcome.WIN -> HakimGoldBright
                    RoundOutcome.PUSH -> LcdAmber
                    else -> LcdGlow
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Green Felt Table
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = TableFelt,
                border = BorderStroke(2.dp, HakimGoldDeep.copy(alpha = 0.85f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(TableFeltLight, TableFelt, Color(0xFF0A271D))
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Dealer Area
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DEALER",
                                style = MaterialTheme.typography.labelMedium,
                                color = IvoryCream.copy(alpha = 0.8f)
                            )
                            if (dealerHand.isNotEmpty()) {
                                ScorePill(
                                    text = if (phase == BlackjackPhase.PLAYER_TURN) "$dealerScore+" else "$dealerScore",
                                    accent = MutedSage
                                )
                            }
                        }
                        if (dealerHand.isEmpty()) {
                            PlaceholderCardRow()
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                dealerHand.forEachIndexed { idx, card ->
                                    if (phase == BlackjackPhase.PLAYER_TURN && idx == 1) {
                                        CardBackView()
                                    } else {
                                        PlayingCardView(card)
                                    }
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(1.dp)
                            .background(HakimGold.copy(alpha = 0.35f))
                    )

                    // Player Area
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (playerHand.isEmpty()) {
                            PlaceholderCardRow()
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                playerHand.forEach { card -> PlayingCardView(card) }
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "YOU",
                                style = MaterialTheme.typography.labelMedium,
                                color = HakimGoldBright
                            )
                            if (playerHand.isNotEmpty()) {
                                ScorePill(
                                    text = "$playerScore",
                                    accent = if (playerScore > 21) RubyCrimson else HakimGoldBright
                                )
                            }
                        }
                    }
                }
            }

            if (phase == BlackjackPhase.IDLE || phase == BlackjackPhase.FINISHED) {
                Text(
                    text = "VIRTUAL BET",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSage
                )
                ChipSelectorBar(
                    selectedBet = effectiveBet,
                    maxAffordable = profile.chips,
                    enabled = true,
                    onSelectBet = { selectedBet = it }
                )
                GoldPrimaryButton(
                    text = "DEAL ${formatChips(effectiveBet)}",
                    enabled = profile.chips >= effectiveBet && effectiveBet >= PlayerProfile.MIN_BET,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val newDeck = buildShuffledDeck()
                        val pCards = listOf(newDeck.removeAt(0), newDeck.removeAt(0))
                        val dCards = listOf(newDeck.removeAt(0), newDeck.removeAt(0))
                        deck = newDeck
                        playerHand = pCards
                        dealerHand = dCards
                        activeBet = effectiveBet
                        lastOutcome = null

                        val pScore = handScore(pCards)
                        val dScore = handScore(dCards)
                        when {
                            pScore == 21 && dScore == 21 ->
                                finishRound(activeBet, "Both Blackjack — Push", RoundOutcome.PUSH, activeBet)
                            pScore == 21 -> {
                                val payout = activeBet + (activeBet * 3L) / 2L
                                finishRound(payout, "Natural Blackjack 21! 2.5x", RoundOutcome.WIN, activeBet)
                            }
                            else -> {
                                phase = BlackjackPhase.PLAYER_TURN
                                statusText = "Hit, Stand, or Double Down"
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "blackjack_deal_button"
                )
            } else {
                val canDouble = phase == BlackjackPhase.PLAYER_TURN &&
                    playerHand.size == 2 &&
                    profile.chips >= activeBet * 2L

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GoldPrimaryButton(
                        text = "HIT",
                        enabled = phase == BlackjackPhase.PLAYER_TURN,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (deck.isEmpty()) deck = buildShuffledDeck()
                            val next = playerHand + deck.removeAt(0)
                            playerHand = next
                            val score = handScore(next)
                            if (score > 21) {
                                finishRound(0L, "Bust ($score) — Dealer wins", RoundOutcome.LOSS, activeBet)
                            } else if (score == 21) {
                                runDealerTurn(activeBet, next, dealerHand, deck)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "blackjack_hit_button"
                    )
                    EmeraldOutlinedButton(
                        text = "STAND",
                        enabled = phase == BlackjackPhase.PLAYER_TURN,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            runDealerTurn(activeBet, playerHand, dealerHand, deck)
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "blackjack_stand_button"
                    )
                }
                if (canDouble) {
                    EmeraldOutlinedButton(
                        text = "DOUBLE DOWN (${formatChips(activeBet * 2L)})",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val doubledBet = activeBet * 2L
                            activeBet = doubledBet
                            if (deck.isEmpty()) deck = buildShuffledDeck()
                            val next = playerHand + deck.removeAt(0)
                            playerHand = next
                            val score = handScore(next)
                            if (score > 21) {
                                finishRound(0L, "Double Bust ($score)", RoundOutcome.LOSS, doubledBet)
                            } else {
                                runDealerTurn(doubledBet, next, dealerHand, deck)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "blackjack_double_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun ScorePill(text: String, accent: Color) {
    Surface(
        color = ObsidianEmerald.copy(alpha = 0.78f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun PlaceholderCardRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(2) {
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(92.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, HakimGold.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                    .background(ObsidianEmerald.copy(alpha = 0.25f))
            )
        }
    }
}

@Composable
private fun PlayingCardView(card: PlayingCard) {
    val inkColor = if (card.redSuit) RubyCrimson else Color(0xFF14241E)
    Surface(
        modifier = Modifier
            .width(64.dp)
            .height(94.dp),
        shape = RoundedCornerShape(10.dp),
        color = IvoryCream,
        border = BorderStroke(1.2.dp, HakimGoldDeep.copy(alpha = 0.75f)),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = card.rank,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = inkColor
            )
            Text(
                text = card.suit,
                fontSize = 26.sp,
                color = inkColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = card.rank,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = inkColor.copy(alpha = 0.65f),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CardBackView() {
    Box(
        modifier = Modifier
            .width(64.dp)
            .height(94.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0A241B))
            .border(1.5.dp, HakimGold, RoundedCornerShape(10.dp))
            .padding(5.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(6.dp))
                .border(1.dp, HakimGold.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF153D2E), Color(0xFF091B15))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "H",
                style = MaterialTheme.typography.titleMedium,
                color = HakimGoldBright
            )
        }
    }
}
