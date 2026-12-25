package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class HakimRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google to access Hakim Casino.")

    private fun sanitizedDisplayName(raw: String?): String {
        val cleaned = raw?.trim().orEmpty()
        return if (cleaned.isEmpty()) "Hakim Player" else cleaned.take(40)
    }

    private fun todayUtcKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    fun todayKey(): String = todayUtcKey()

    fun observeProfile(userId: String): Flow<PlayerProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        PlayerProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeRounds(userId: String): Flow<List<GameRound>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$userId/rounds"
        emitAll(
            db.collection("users").document(userId).collection("rounds")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GameRound::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyLeaderboardEntry(userId: String): Flow<LeaderboardEntry?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "leaderboard/$userId"
        emitAll(
            db.collection("leaderboard").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        LeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(userId: String): Flow<List<LeaderboardEntry>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("publicVisible", true)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.chips }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileInitialized(defaultName: String?): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val boardRef = db.collection("leaderboard").document(uid)
            val cleanName = sanitizedDisplayName(defaultName)

            docPath = userRef.path
            val userSnap = userRef.get().await()
            if (!userSnap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "chips" to PlayerProfile.STARTING_CHIPS,
                    "totalWon" to 0L,
                    "totalWagered" to 0L,
                    "gamesPlayed" to 0L,
                    "wins" to 0L,
                    "biggestWin" to 0L,
                    "currentStreak" to 0L,
                    "bestStreak" to 0L,
                    "dailyBonusDay" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(payload).await()
            }

            docPath = boardRef.path
            val boardSnap = boardRef.get().await()
            if (!boardSnap.exists()) {
                val currentChips = (userSnap.get("chips") as? Number)?.toLong()
                    ?: PlayerProfile.STARTING_CHIPS
                val currentWins = (userSnap.get("wins") as? Number)?.toLong() ?: 0L
                val currentBest = (userSnap.get("biggestWin") as? Number)?.toLong() ?: 0L
                val currentName = sanitizedDisplayName(userSnap.getString("displayName") ?: cleanName)
                val boardPayload = mapOf(
                    "userId" to uid,
                    "displayName" to currentName,
                    "chips" to currentChips.coerceIn(0L, PlayerProfile.MAX_CHIPS),
                    "wins" to currentWins.coerceAtLeast(0L),
                    "biggestWin" to currentBest.coerceAtLeast(0L),
                    "favoriteGame" to "NONE",
                    "publicVisible" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                boardRef.set(boardPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordRound(
        profile: PlayerProfile,
        game: GameType,
        bet: Long,
        payout: Long,
        summary: String,
        outcome: RoundOutcome
    ): Result<PlayerProfile> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val safeBet = bet.coerceIn(1L, PlayerProfile.MAX_BET)
            val safePayout = payout.coerceIn(0L, 100_000_000L)
            val netChange = (safePayout - safeBet).coerceIn(-PlayerProfile.MAX_BET, 100_000_000L)
            val safeSummary = summary.trim().ifEmpty { game.label }.take(80)

            val newChips = (profile.chips + netChange).coerceIn(0L, PlayerProfile.MAX_CHIPS)
            val newGamesPlayed = (profile.gamesPlayed + 1L).coerceAtMost(100_000_000L)
            val won = outcome == RoundOutcome.WIN
            val newWins = if (won) (profile.wins + 1L).coerceAtMost(newGamesPlayed) else profile.wins
            val newTotalWon = if (won) (profile.totalWon + safePayout).coerceAtMost(10_000_000_000L) else profile.totalWon
            val newTotalWagered = (profile.totalWagered + safeBet).coerceAtMost(10_000_000_000L)
            val newBiggestWin = if (won) maxOf(profile.biggestWin, safePayout).coerceAtMost(1_000_000_000L) else profile.biggestWin
            val newStreak = when (outcome) {
                RoundOutcome.WIN -> (profile.currentStreak + 1L).coerceAtMost(10_000_000L)
                RoundOutcome.PUSH -> profile.currentStreak
                RoundOutcome.LOSS -> 0L
            }
            val newBestStreak = maxOf(profile.bestStreak, newStreak).coerceAtMost(10_000_000L)

            val userRef = db.collection("users").document(uid)
            val roundRef = userRef.collection("rounds").document()
            val boardRef = db.collection("leaderboard").document(uid)
            docPath = userRef.path

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "chips" to newChips,
                    "totalWon" to newTotalWon,
                    "totalWagered" to newTotalWagered,
                    "gamesPlayed" to newGamesPlayed,
                    "wins" to newWins,
                    "biggestWin" to newBiggestWin,
                    "currentStreak" to newStreak,
                    "bestStreak" to newBestStreak,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                roundRef,
                mapOf(
                    "game" to game.name,
                    "bet" to safeBet,
                    "payout" to safePayout,
                    "netChange" to netChange,
                    "summary" to safeSummary,
                    "outcome" to outcome.name,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                boardRef,
                mapOf(
                    "chips" to newChips,
                    "wins" to newWins,
                    "biggestWin" to newBiggestWin,
                    "favoriteGame" to game.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            Result.success(
                profile.copy(
                    chips = newChips,
                    totalWon = newTotalWon,
                    totalWagered = newTotalWagered,
                    gamesPlayed = newGamesPlayed,
                    wins = newWins,
                    biggestWin = newBiggestWin,
                    currentStreak = newStreak,
                    bestStreak = newBestStreak
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimDailyBonus(profile: PlayerProfile): Result<Long> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val today = todayUtcKey()
            if (profile.dailyBonusDay == today) {
                return Result.failure(IllegalStateException("Daily bonus already claimed today."))
            }
            val newChips = (profile.chips + PlayerProfile.DAILY_BONUS_CHIPS)
                .coerceIn(0L, PlayerProfile.MAX_CHIPS)
            val userRef = db.collection("users").document(uid)
            val boardRef = db.collection("leaderboard").document(uid)
            docPath = userRef.path
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "chips" to newChips,
                    "dailyBonusDay" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                boardRef,
                mapOf(
                    "chips" to newChips,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(newChips)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimEmergencyRefill(profile: PlayerProfile): Result<Long> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            if (profile.chips >= PlayerProfile.MIN_BET) {
                return Result.failure(IllegalStateException("Refill is available when balance is below ${PlayerProfile.MIN_BET} chips."))
            }
            val newChips = (profile.chips + PlayerProfile.REFILL_CHIPS)
                .coerceIn(0L, PlayerProfile.MAX_CHIPS)
            val userRef = db.collection("users").document(uid)
            val boardRef = db.collection("leaderboard").document(uid)
            docPath = userRef.path
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "chips" to newChips,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                boardRef,
                mapOf(
                    "chips" to newChips,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(newChips)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateDisplayName(newName: String): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleaned = newName.trim()
            require(cleaned.length in 1..40) { "Display name must be 1 to 40 characters." }
            val userRef = db.collection("users").document(uid)
            val boardRef = db.collection("leaderboard").document(uid)
            docPath = userRef.path
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "displayName" to cleaned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                boardRef,
                mapOf(
                    "displayName" to cleaned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(cleaned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setLeaderboardVisibility(visible: Boolean): Result<Unit> {
        var docPath = "leaderboard/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val boardRef = db.collection("leaderboard").document(uid)
            docPath = boardRef.path
            boardRef.update(
                mapOf(
                    "publicVisible" to visible,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
