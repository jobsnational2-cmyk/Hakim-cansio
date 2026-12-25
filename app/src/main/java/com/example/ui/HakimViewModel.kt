package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameRound
import com.example.data.GameType
import com.example.data.HakimRepository
import com.example.data.LeaderboardEntry
import com.example.data.PlayerProfile
import com.example.data.RoundOutcome
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HakimViewModel(
    private val userId: String,
    private val initialDisplayName: String?,
    private val repository: HakimRepository
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfileInitialized(initialDisplayName)
                .onFailure { error ->
                    _statusMessage.value = error.localizedMessage ?: "Unable to initialize cloud wallet."
                }
        }
    }

    val profileState: StateFlow<UiState<PlayerProfile>> = repository.observeProfile(userId)
        .map<PlayerProfile?, UiState<PlayerProfile>> { profile ->
            if (profile != null) {
                UiState.Success(profile)
            } else {
                UiState.Loading
            }
        }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            emit(UiState.Error(root.localizedMessage ?: "Failed to load player profile."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val roundsState: StateFlow<UiState<List<GameRound>>> = repository.observeRounds(userId)
        .map<List<GameRound>, UiState<List<GameRound>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            emit(UiState.Error(root.localizedMessage ?: "Failed to load round history."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val myLeaderboardEntry: StateFlow<LeaderboardEntry?> = repository.observeMyLeaderboardEntry(userId)
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = repository.observeLeaderboard(userId)
        .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            emit(UiState.Error(root.localizedMessage ?: "Failed to load leaderboard."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    fun isDailyBonusAvailable(profile: PlayerProfile): Boolean =
        profile.dailyBonusDay != repository.todayKey()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun recordRound(
        game: GameType,
        bet: Long,
        payout: Long,
        summary: String,
        outcome: RoundOutcome
    ) {
        val current = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.recordRound(current, game, bet, payout, summary, outcome)
                .onFailure { error ->
                    _statusMessage.value = error.localizedMessage ?: "Could not sync round to cloud."
                }
        }
    }

    fun claimDailyBonus() {
        val current = (profileState.value as? UiState.Success)?.data ?: return
        if (!isDailyBonusAvailable(current) || _isBusy.value) return
        _isBusy.value = true
        viewModelScope.launch {
            repository.claimDailyBonus(current)
                .onSuccess {
                    _statusMessage.value = "+${PlayerProfile.DAILY_BONUS_CHIPS} daily virtual chips claimed!"
                }
                .onFailure { error ->
                    _statusMessage.value = error.localizedMessage ?: "Unable to claim daily bonus."
                }
            _isBusy.value = false
        }
    }

    fun claimEmergencyRefill() {
        val current = (profileState.value as? UiState.Success)?.data ?: return
        if (current.chips >= PlayerProfile.MIN_BET || _isBusy.value) return
        _isBusy.value = true
        viewModelScope.launch {
            repository.claimEmergencyRefill(current)
                .onSuccess {
                    _statusMessage.value = "+${PlayerProfile.REFILL_CHIPS} virtual chips refilled!"
                }
                .onFailure { error ->
                    _statusMessage.value = error.localizedMessage ?: "Unable to refill chips."
                }
            _isBusy.value = false
        }
    }

    fun updateDisplayName(name: String) {
        if (_isBusy.value) return
        val cleaned = name.trim()
        if (cleaned.isEmpty() || cleaned.length > 40) {
            _statusMessage.value = "Display name must be between 1 and 40 characters."
            return
        }
        _isBusy.value = true
        viewModelScope.launch {
            repository.updateDisplayName(cleaned)
                .onSuccess { _statusMessage.value = "Display name updated." }
                .onFailure { error ->
                    _statusMessage.value = error.localizedMessage ?: "Could not update name."
                }
            _isBusy.value = false
        }
    }

    fun setLeaderboardVisibility(visible: Boolean) {
        viewModelScope.launch {
            repository.setLeaderboardVisibility(visible)
                .onSuccess {
                    _statusMessage.value = if (visible) {
                        "Visible on global leaderboard."
                    } else {
                        "Hidden from global leaderboard."
                    }
                }
                .onFailure { error ->
                    _statusMessage.value = error.localizedMessage ?: "Could not update visibility."
                }
        }
    }
}
