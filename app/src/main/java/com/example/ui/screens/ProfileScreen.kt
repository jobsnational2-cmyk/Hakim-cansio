package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameRound
import com.example.data.LeaderboardEntry
import com.example.data.PlayerProfile
import com.example.data.RoundOutcome
import com.example.data.UiState
import com.example.ui.components.EmeraldOutlinedButton
import com.example.ui.components.LcdReadoutBox
import com.example.ui.components.formatChips
import com.example.ui.theme.CardEmerald
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.HairlineEmerald
import com.example.ui.theme.HakimGold
import com.example.ui.theme.HakimGoldBright
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.LcdAmber
import com.example.ui.theme.LcdGlow
import com.example.ui.theme.MutedSage
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RubyCrimson

@Composable
fun ProfileScreen(
    profile: PlayerProfile,
    roundsState: UiState<List<GameRound>>,
    myLeaderboardEntry: LeaderboardEntry?,
    onUpdateDisplayName: (String) -> Unit,
    onTogglePublic: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditNameDialog by remember { mutableStateOf(false) }
    var draftName by remember(profile.displayName) { mutableStateOf(profile.displayName) }

    val winRate = if (profile.gamesPlayed > 0L) {
        ((profile.wins * 100L) / profile.gamesPlayed).toInt()
    } else {
        0
    }
    val publicVisible = myLeaderboardEntry?.publicVisible ?: true

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianEmerald),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = HakimGoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Cloud-Synced Virtual Wallet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSage
                    )
                }
                IconButton(
                    onClick = {
                        draftName = profile.displayName
                        showEditNameDialog = true
                    },
                    modifier = Modifier.testTag("edit_display_name_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit display name",
                        tint = HakimGoldBright
                    )
                }
            }

            LcdReadoutBox(
                label = "TOTAL VIRTUAL CHIPS",
                value = formatChips(profile.chips),
                secondaryValue = "WIN RATE $winRate%",
                accentColor = LcdGlow,
                modifier = Modifier.fillMaxWidth()
            )

            // Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard("Games", profile.gamesPlayed.toString(), IvoryCream, Modifier.weight(1f))
                StatCard("Wins", profile.wins.toString(), LcdGlow, Modifier.weight(1f))
                StatCard("Best Streak", profile.bestStreak.toString(), LcdAmber, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard("Biggest Win", formatChips(profile.biggestWin), HakimGoldBright, Modifier.weight(1f))
                StatCard("Total Won", formatChips(profile.totalWon), LcdGlow, Modifier.weight(1f))
            }

            // Leaderboard Privacy Toggle
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardEmerald,
                border = BorderStroke(1.dp, HairlineEmerald),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = null,
                        tint = HakimGoldBright
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Show on Global Leaderboard",
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryCream
                        )
                        Text(
                            text = "Shares only your nickname and virtual chip score.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSage
                        )
                    }
                    Switch(
                        checked = publicVisible,
                        onCheckedChange = onTogglePublic,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianEmerald,
                            checkedTrackColor = HakimGold,
                            uncheckedThumbColor = MutedSage,
                            uncheckedTrackColor = DeepEmerald
                        ),
                        modifier = Modifier.testTag("leaderboard_visibility_switch")
                    )
                }
            }

            // Recent Rounds History
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = HakimGoldBright,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Recent Rounds",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryCream
                )
            }

            when (roundsState) {
                is UiState.Loading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = HakimGoldBright)
                }
                is UiState.Error -> Text(
                    text = roundsState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = RubyCrimson
                )
                is UiState.Success -> {
                    val rounds = roundsState.data
                    if (rounds.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CardEmerald,
                            border = BorderStroke(1.dp, HairlineEmerald),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.history_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSage,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rounds.take(12).forEach { round ->
                                RoundHistoryRow(round)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.virtual_chips_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MutedSage.copy(alpha = 0.72f)
            )

            EmeraldOutlinedButton(
                text = stringResource(R.string.sign_out),
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth(),
                testTag = "sign_out_button"
            )
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = CardEmerald,
            title = { Text("Edit Display Name", color = IvoryCream) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { if (it.length <= 40) draftName = it },
                    label = { Text("Public Nickname (1–40 chars)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HakimGold,
                        unfocusedBorderColor = HairlineEmerald,
                        focusedTextColor = IvoryCream,
                        unfocusedTextColor = IvoryCream,
                        focusedLabelColor = HakimGoldBright,
                        unfocusedLabelColor = MutedSage
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("display_name_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateDisplayName(draftName)
                        showEditNameDialog = false
                    },
                    enabled = draftName.trim().isNotEmpty(),
                    modifier = Modifier.testTag("save_display_name_button")
                ) {
                    Text("Save", color = HakimGoldBright)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Cancel", color = MutedSage)
                }
            }
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardEmerald,
        border = BorderStroke(1.dp, HairlineEmerald),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MutedSage,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RoundHistoryRow(round: GameRound) {
    val outcomeColor = when (round.roundOutcome) {
        RoundOutcome.WIN -> LcdGlow
        RoundOutcome.PUSH -> LcdAmber
        RoundOutcome.LOSS -> RubyCrimson
    }
    val deltaPrefix = if (round.netChange > 0L) "+" else ""
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardEmerald,
        border = BorderStroke(1.dp, HairlineEmerald),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = round.gameType.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = IvoryCream,
                    maxLines = 1
                )
                Text(
                    text = round.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSage,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "$deltaPrefix${formatChips(round.netChange)}",
                style = MaterialTheme.typography.labelLarge,
                color = outcomeColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
