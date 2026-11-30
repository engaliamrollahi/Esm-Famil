package com.example.online

import androidx.annotation.Keep
import com.example.model.Category
import com.example.model.GameVariant
import com.example.model.MultiplayerParticipant
import com.example.model.OnlineRoomStatus
import com.example.model.PlayerAvatar
import com.example.model.REFEREE_AUTO
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val customPhotoBase64: String = "",
    val avatarId: String = PlayerAvatar.PEN_MASTER.name,
    val totalWins: Int = 0,
    val totalCareerScore: Int = 0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class OnlinePlayerEntryDoc(
    val uid: String = "",
    val name: String = "",
    val avatarId: String = PlayerAvatar.PEN_MASTER.name,
    val photoUrl: String = "",
    val customPhotoBase64: String = "",
    val totalScore: Int = 0,
    val lastRoundScore: Int = 0,
    val submittedRound: Int = 0,
    val answers: Map<String, String> = emptyMap(),
) {
    fun toMap(): Map<String, Any> = mapOf(
        "uid" to uid,
        "name" to name.take(40).ifBlank { "بازیکن" },
        "avatarId" to avatarId.take(32).ifBlank { PlayerAvatar.PEN_MASTER.name },
        "photoUrl" to photoUrl.take(512),
        "customPhotoBase64" to customPhotoBase64.take(24000),
        "totalScore" to totalScore.coerceIn(0, 1_000_000),
        "lastRoundScore" to lastRoundScore.coerceIn(0, 10_000),
        "submittedRound" to submittedRound.coerceIn(0, 20),
        "answers" to answers.entries.take(24).associate { it.key to it.value },
    )

    fun toCategoryAnswersMap(): Map<Category, String> {
        return Category.entries.associateWith { cat -> answers[cat.name].orEmpty() }
    }

    fun toParticipant(hostUid: String, selectedRefereeId: String, currentRound: Int): MultiplayerParticipant {
        val avatar = runCatching { PlayerAvatar.valueOf(avatarId) }.getOrDefault(PlayerAvatar.PEN_MASTER)
        return MultiplayerParticipant(
            id = uid,
            name = name.ifBlank { "بازیکن" },
            avatar = avatar,
            photoBase64 = customPhotoBase64,
            photoUrl = photoUrl,
            isHost = uid == hostUid,
            isReferee = uid == selectedRefereeId,
            totalScore = totalScore,
            lastRoundScore = lastRoundScore,
            hasSubmittedRound = currentRound > 0 && submittedRound >= currentRound,
        )
    }
}

@Keep
@IgnoreExtraProperties
data class OnlineRoomDoc(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val status: String = "waiting",
    val gameVariant: String = GameVariant.CLASSIC.name,
    val roundNumber: Int = 0,
    val totalRounds: Int = 3,
    val timerSeconds: Int = 120,
    val targetLetter: String = "",
    val secondaryTargetLetter: String = "",
    val selectedRefereeId: String = REFEREE_AUTO,
    val refereeName: String = "",
    val stoppedByUid: String = "",
    val stoppedByName: String = "",
    val memberUids: List<String> = emptyList(),
    val players: Map<String, OnlinePlayerEntryDoc> = emptyMap(),
    val verdicts: Map<String, Boolean> = emptyMap(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    fun parsedStatus(): OnlineRoomStatus {
        return when (status) {
            "waiting" -> OnlineRoomStatus.WAITING
            "playing" -> OnlineRoomStatus.PLAYING
            "results" -> OnlineRoomStatus.RESULTS
            "finished" -> OnlineRoomStatus.FINISHED
            else -> OnlineRoomStatus.WAITING
        }
    }

    fun parsedVariant(): GameVariant {
        return GameVariant.entries.find { it.name == gameVariant || it.id == gameVariant }
            ?: GameVariant.CLASSIC
    }

    fun orderedParticipants(): List<MultiplayerParticipant> {
        val orderedIds = if (memberUids.isNotEmpty()) memberUids else players.keys.toList()
        return orderedIds.mapNotNull { uid ->
            players[uid]?.toParticipant(hostUid, selectedRefereeId, roundNumber)
        }
    }
}
