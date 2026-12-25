package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class GameType(val label: String, val route: String) {
    SLOTS("Royal Slots", "slots"),
    BLACKJACK("Blackjack 21", "blackjack"),
    ROULETTE("Roulette Wheel", "roulette"),
    DICE("Hi-Lo Dice", "dice");

    companion object {
        fun fromRaw(raw: String?): GameType =
            entries.firstOrNull { it.name == raw } ?: SLOTS
    }
}

enum class RoundOutcome(val label: String) {
    WIN("WIN"),
    LOSS("LOSS"),
    PUSH("PUSH");

    companion object {
        fun fromRaw(raw: String?): RoundOutcome =
            entries.firstOrNull { it.name == raw } ?: LOSS
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Hakim Player",
    val chips: Long = STARTING_CHIPS,
    val totalWon: Long = 0L,
    val totalWagered: Long = 0L,
    val gamesPlayed: Long = 0L,
    val wins: Long = 0L,
    val biggestWin: Long = 0L,
    val currentStreak: Long = 0L,
    val bestStreak: Long = 0L,
    val dailyBonusDay: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val STARTING_CHIPS = 2_500L
        const val DAILY_BONUS_CHIPS = 500L
        const val REFILL_CHIPS = 500L
        const val MIN_BET = 25L
        const val MAX_BET = 1_000_000L
        const val MAX_CHIPS = 1_000_000_000L
    }
}

@Keep
@IgnoreExtraProperties
data class GameRound(
    @DocumentId val id: String = "",
    val game: String = GameType.SLOTS.name,
    val bet: Long = 0L,
    val payout: Long = 0L,
    val netChange: Long = 0L,
    val summary: String = "",
    val outcome: String = RoundOutcome.LOSS.name,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val gameType: GameType get() = GameType.fromRaw(game)
    val roundOutcome: RoundOutcome get() = RoundOutcome.fromRaw(outcome)
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Hakim Player",
    val chips: Long = 0L,
    val wins: Long = 0L,
    val biggestWin: Long = 0L,
    val favoriteGame: String = "NONE",
    val publicVisible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
