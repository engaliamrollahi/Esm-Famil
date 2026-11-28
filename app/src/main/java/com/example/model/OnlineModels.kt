package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class OnlineRoomStatus(val wireValue: String) {
    WAITING("waiting"),
    PLAYING("playing"),
    ROUND_RESULT("round_result"),
    FINISHED("finished"),
    ABANDONED("abandoned");

    companion object {
        fun fromWire(raw: String?): OnlineRoomStatus {
            return entries.firstOrNull { it.wireValue == raw } ?: WAITING
        }
    }
}

@Keep
@IgnoreExtraProperties
data class OnlineUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "بازیکن",
    val avatarId: String = PlayerAvatar.PEN_MASTER.name,
    val onlineScore: Long = 0L,
    val onlineWins: Long = 0L,
    val onlineGames: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class OnlineRoom(
    @DocumentId val roomCode: String = "",
    val hostUid: String = "",
    val hostName: String = "میزبان",
    val hostAvatar: String = PlayerAvatar.PEN_MASTER.name,
    val guestUid: String? = null,
    val guestName: String? = null,
    val guestAvatar: String? = null,
    val participantUids: List<String> = emptyList(),
    val publicRoom: Boolean = true,
    val status: String = OnlineRoomStatus.WAITING.wireValue,
    val totalRounds: Long = 3L,
    val timerSeconds: Long = 120L,
    val roundNumber: Long = 1L,
    val targetLetter: String = "م",
    val stopPressedRound: Long = 0L,
    val stopPressedBy: String? = null,
    val hostAnswersRound: Long = 0L,
    val hostAnswers: Map<String, String> = emptyMap(),
    val guestAnswersRound: Long = 0L,
    val guestAnswers: Map<String, String> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val roomStatus: OnlineRoomStatus get() = OnlineRoomStatus.fromWire(status)
}

sealed interface OnlineUiState<out T> {
    data object Loading : OnlineUiState<Nothing>
    data class Success<T>(val data: T) : OnlineUiState<T>
    data class Error(val message: String) : OnlineUiState<Nothing>
}
