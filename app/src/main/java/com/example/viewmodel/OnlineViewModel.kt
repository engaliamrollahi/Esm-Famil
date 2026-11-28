package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OnlineRepository
import com.example.model.Category
import com.example.model.OnlineRoom
import com.example.model.OnlineRoomStatus
import com.example.model.OnlineUiState
import com.example.model.OnlineUserProfile
import com.example.model.PlayerAvatar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class OnlineViewModel(
    private val repository: OnlineRepository,
    val currentUserId: String,
) : ViewModel() {

    private val _activeRoomCode = MutableStateFlow<String?>(null)
    val activeRoomCode: StateFlow<String?> = _activeRoomCode.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _onlineMessage = MutableStateFlow<String?>(null)
    val onlineMessage: StateFlow<String?> = _onlineMessage.asStateFlow()

    private var profileSyncedThisSession = false
    private val recordedStatsRooms = mutableSetOf<String>()

    val userProfileState: StateFlow<OnlineUiState<OnlineUserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .map<OnlineUserProfile?, OnlineUiState<OnlineUserProfile?>> { OnlineUiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(OnlineUiState.Error(mapFriendlyError(error)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = OnlineUiState.Loading,
            )

    val publicRoomsState: StateFlow<OnlineUiState<List<OnlineRoom>>> =
        repository.observePublicWaitingRooms(currentUserId)
            .map<List<OnlineRoom>, OnlineUiState<List<OnlineRoom>>> { OnlineUiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(OnlineUiState.Error(mapFriendlyError(error)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = OnlineUiState.Loading,
            )

    val activeRoomState: StateFlow<OnlineUiState<OnlineRoom?>> =
        _activeRoomCode
            .flatMapLatest { roomCode ->
                if (roomCode.isNullOrBlank()) {
                    flowOf<OnlineUiState<OnlineRoom?>>(OnlineUiState.Success(null))
                } else {
                    repository.observeRoom(roomCode)
                        .map<OnlineRoom?, OnlineUiState<OnlineRoom?>> { OnlineUiState.Success(it) }
                        .catch { error ->
                            if (error is CancellationException) throw error
                            emit(OnlineUiState.Error(mapFriendlyError(error)))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = OnlineUiState.Success(null),
            )

    fun clearMessage() {
        _onlineMessage.value = null
    }

    fun syncProfileIfNeeded(displayName: String, avatar: PlayerAvatar) {
        if (profileSyncedThisSession) return
        profileSyncedThisSession = true
        viewModelScope.launch {
            repository.ensureUserProfile(displayName = displayName, avatar = avatar)
                .onFailure { error ->
                    profileSyncedThisSession = false
                    _onlineMessage.value = mapFriendlyError(error)
                }
        }
    }

    fun createRoom(
        hostName: String,
        hostAvatar: PlayerAvatar,
        publicRoom: Boolean,
        totalRounds: Int,
        timerSeconds: Int,
        firstLetter: String,
    ) {
        if (_isBusy.value) return
        _isBusy.value = true
        _onlineMessage.value = null
        viewModelScope.launch {
            try {
                repository.ensureUserProfile(hostName, hostAvatar)
                val result = repository.createRoom(
                    hostName = hostName,
                    hostAvatar = hostAvatar,
                    publicRoom = publicRoom,
                    totalRounds = totalRounds,
                    timerSeconds = timerSeconds,
                    firstLetter = firstLetter,
                )
                result.onSuccess { code ->
                    _activeRoomCode.value = code
                }.onFailure { error ->
                    _onlineMessage.value = mapFriendlyError(error)
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun joinRoom(
        roomCode: String,
        guestName: String,
        guestAvatar: PlayerAvatar,
    ) {
        if (_isBusy.value) return
        val normalized = roomCode.trim().uppercase()
        if (!OnlineRepository.ROOM_CODE_REGEX.matches(normalized)) {
            _onlineMessage.value = "کد اتاق باید ۶ حرف انگلیسی یا عدد باشد."
            return
        }
        _isBusy.value = true
        _onlineMessage.value = null
        viewModelScope.launch {
            try {
                repository.ensureUserProfile(guestName, guestAvatar)
                val result = repository.joinRoom(
                    rawCode = normalized,
                    guestName = guestName,
                    guestAvatar = guestAvatar,
                )
                result.onSuccess { joinedRoom ->
                    _activeRoomCode.value = joinedRoom.roomCode.ifBlank { normalized }
                }.onFailure { error ->
                    _onlineMessage.value = mapFriendlyError(error)
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun startRound(
        roomCode: String,
        roundNumber: Int,
        totalRounds: Int,
        timerSeconds: Int,
        targetLetter: String,
    ) {
        viewModelScope.launch {
            repository.startRound(
                roomCode = roomCode,
                roundNumber = roundNumber,
                totalRounds = totalRounds,
                timerSeconds = timerSeconds,
                targetLetter = targetLetter,
            ).onFailure { error ->
                _onlineMessage.value = mapFriendlyError(error)
            }
        }
    }

    fun submitStopAndAnswers(
        roomCode: String,
        isHost: Boolean,
        roundNumber: Int,
        answers: Map<Category, String>,
        triggeredByPeerStop: Boolean,
    ) {
        viewModelScope.launch {
            if (!triggeredByPeerStop) {
                repository.pressStop(roomCode = roomCode, roundNumber = roundNumber)
                    .onFailure { error ->
                        _onlineMessage.value = mapFriendlyError(error)
                    }
            }
            repository.submitAnswers(
                roomCode = roomCode,
                isHost = isHost,
                roundNumber = roundNumber,
                answers = answers,
            ).onFailure { error ->
                _onlineMessage.value = mapFriendlyError(error)
            }
        }
    }

    fun markRoundOutcome(roomCode: String, isFinished: Boolean) {
        viewModelScope.launch {
            repository.markRoundOutcome(roomCode = roomCode, isFinished = isFinished)
                .onFailure { error ->
                    _onlineMessage.value = mapFriendlyError(error)
                }
        }
    }

    fun recordMatchStatsOnce(roomCode: String, scoreEarned: Int, won: Boolean) {
        if (!recordedStatsRooms.add(roomCode)) return
        viewModelScope.launch {
            repository.recordOnlineMatchStats(
                userId = currentUserId,
                scoreEarned = scoreEarned,
                won = won,
            )
        }
    }

    fun leaveOrAbandonRoom(currentRoom: OnlineRoom?) {
        val code = _activeRoomCode.value ?: currentRoom?.roomCode
        _activeRoomCode.value = null
        if (code.isNullOrBlank()) return

        val status = currentRoom?.roomStatus
        if (status == OnlineRoomStatus.FINISHED || status == OnlineRoomStatus.ABANDONED) {
            return
        }

        viewModelScope.launch {
            repository.abandonRoom(code)
        }
    }

    fun detachRoomLocally() {
        _activeRoomCode.value = null
    }

    suspend fun prepareSignOut() {
        val currentCode = _activeRoomCode.value
        val currentRoom = (activeRoomState.value as? OnlineUiState.Success)?.data
        _activeRoomCode.value = null
        if (!currentCode.isNullOrBlank() &&
            currentRoom?.roomStatus != OnlineRoomStatus.FINISHED &&
            currentRoom?.roomStatus != OnlineRoomStatus.ABANDONED
        ) {
            repository.abandonRoom(currentCode)
        }
    }

    private fun mapFriendlyError(error: Throwable): String {
        val msg = error.localizedMessage ?: return "خطا در برقراری ارتباط آنلاین."
        return when {
            msg.contains("PERMISSION_DENIED", ignoreCase = true) ->
                "دسترسی به این اتاق مجاز نیست یا وضعیت اتاق تغییر کرده است."
            msg.contains("UNAVAILABLE", ignoreCase = true) ||
                msg.contains("network", ignoreCase = true) ->
                "اتصال اینترنت برقرار نیست؛ لطفاً شبکه خود را بررسی کنید."
            else -> msg
        }
    }
}
