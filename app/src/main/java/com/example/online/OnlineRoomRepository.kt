package com.example.online

import android.content.Context
import com.example.R
import com.example.model.Category
import com.example.model.GameVariant
import com.example.model.MAX_MULTIPLAYER_PLAYERS
import com.example.model.PlayerAvatar
import com.example.model.REFEREE_AUTO
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class OnlineRoomRepository(context: Context) {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.getString(R.string.firestore_database_id)
    )

    suspend fun syncUserProfile(
        uid: String,
        displayName: String,
        email: String,
        photoUrl: String,
        customPhotoBase64: String,
        avatar: PlayerAvatar,
        totalWins: Int,
        totalCareerScore: Int,
    ): Result<Unit> = runCatching {
        val docRef = db.collection("users").document(uid)
        val existing = try {
            docRef.get().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$uid")
        }

        val payload = hashMapOf<String, Any>(
            "userId" to uid,
            "displayName" to displayName.take(40).ifBlank { "بازیکن" },
            "email" to email.take(160),
            "photoUrl" to photoUrl.take(512),
            "customPhotoBase64" to customPhotoBase64.take(24000),
            "avatarId" to avatar.name.take(32),
            "totalWins" to totalWins.coerceIn(0, 1_000_000),
            "totalCareerScore" to totalCareerScore.coerceIn(0, 100_000_000),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (!existing.exists()) {
            payload["createdAt"] = FieldValue.serverTimestamp()
            try {
                docRef.set(payload).await()
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, "users/$uid")
            }
        } else {
            val createdAt = existing.getTimestamp("createdAt")
            if (createdAt != null) {
                payload["createdAt"] = createdAt
            }
            try {
                docRef.update(payload).await()
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            }
        }
    }

    suspend fun fetchUserProfile(uid: String): Result<UserProfileDoc?> = runCatching {
        val snap = try {
            db.collection("users").document(uid).get().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$uid")
        }
        snap.toObject(UserProfileDoc::class.java)
    }

    suspend fun createRoom(
        roomCode: String,
        hostEntry: OnlinePlayerEntryDoc,
        variant: GameVariant,
        totalRounds: Int,
        timerSeconds: Int,
    ): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        val docRef = db.collection("online_rooms").document(code)
        val safeHost = hostEntry.copy(
            totalScore = 0,
            lastRoundScore = 0,
            submittedRound = 0,
            answers = emptyMap(),
        )
        val payload = hashMapOf<String, Any>(
            "roomCode" to code,
            "hostUid" to safeHost.uid,
            "hostName" to safeHost.name.take(40).ifBlank { "بازیکن" },
            "status" to "waiting",
            "gameVariant" to variant.name,
            "roundNumber" to 0,
            "totalRounds" to totalRounds.coerceIn(1, 10),
            "timerSeconds" to timerSeconds.coerceIn(0, 600),
            "targetLetter" to "",
            "secondaryTargetLetter" to "",
            "selectedRefereeId" to REFEREE_AUTO,
            "refereeName" to "",
            "stoppedByUid" to "",
            "stoppedByName" to "",
            "memberUids" to listOf(safeHost.uid),
            "players" to mapOf(safeHost.uid to safeHost.toMap()),
            "verdicts" to emptyMap<String, Boolean>(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        try {
            docRef.set(payload).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "online_rooms/$code")
        }
    }

    suspend fun joinRoom(
        roomCode: String,
        guestEntry: OnlinePlayerEntryDoc,
    ): Result<OnlineRoomDoc> = runCatching {
        val code = normalizeRoomCode(roomCode)
        require(ROOM_CODE_REGEX.matches(code)) {
            "کد اتاق باید ۶ حرف یا عدد انگلیسی باشد."
        }
        val docRef = db.collection("online_rooms").document(code)
        val snap = try {
            docRef.get().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "online_rooms/$code")
        }
        if (!snap.exists()) {
            error("اتاقی با کد $code پیدا نشد.")
        }
        val existing = snap.toObject(OnlineRoomDoc::class.java)
            ?: error("اطلاعات اتاق معتبر نیست.")

        if (guestEntry.uid in existing.memberUids) {
            return@runCatching existing
        }
        if (existing.status != "waiting") {
            error("این مسابقه هم‌اکنون شروع شده است و امکان پیوستن نیست.")
        }
        if (existing.memberUids.size >= MAX_MULTIPLAYER_PLAYERS) {
            error("ظرفیت اتاق تکمیل است (حداکثر ۱۲ بازیکن).")
        }

        val safeGuest = guestEntry.copy(
            totalScore = 0,
            lastRoundScore = 0,
            submittedRound = 0,
            answers = emptyMap(),
        )
        val nextMembers = existing.memberUids + guestEntry.uid
        try {
            docRef.update(
                mapOf(
                    "memberUids" to nextMembers,
                    "players.${guestEntry.uid}" to safeGuest.toMap(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$code")
        }
        existing.copy(
            memberUids = nextMembers,
            players = existing.players + (guestEntry.uid to safeGuest),
        )
    }

    suspend fun leaveRoom(roomCode: String, uid: String): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        val docRef = db.collection("online_rooms").document(code)
        val snap = docRef.get().await()
        if (!snap.exists()) return@runCatching
        val room = snap.toObject(OnlineRoomDoc::class.java) ?: return@runCatching
        if (room.hostUid == uid) {
            try {
                docRef.delete().await()
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, "online_rooms/$code")
            }
        } else if (uid in room.memberUids) {
            val nextMembers = room.memberUids.filter { it != uid }
            val nextPlayers = room.players.filterKeys { it != uid }.mapValues { it.value.toMap() }
            try {
                docRef.update(
                    mapOf(
                        "memberUids" to nextMembers,
                        "players" to nextPlayers,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$code")
            }
        }
    }

    suspend fun deleteRoom(roomCode: String): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        try {
            db.collection("online_rooms").document(code).delete().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "online_rooms/$code")
        }
    }

    fun observeRoom(roomCode: String): Flow<Result<OnlineRoomDoc?>> = callbackFlow {
        val code = normalizeRoomCode(roomCode)
        val registration = db.collection("online_rooms").document(code)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    trySend(Result.failure(RuntimeException(friendlyFirestoreMessage(err), err)))
                    return@addSnapshotListener
                }
                val doc = snap?.takeIf { it.exists() }?.let {
                    it.toObject(OnlineRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                trySend(Result.success(doc))
            }
        awaitClose { registration.remove() }
    }

    suspend fun updateRoomConfig(
        roomCode: String,
        variant: GameVariant,
        totalRounds: Int,
        timerSeconds: Int,
        selectedRefereeId: String,
        refereeName: String,
    ): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        try {
            db.collection("online_rooms").document(code).update(
                mapOf(
                    "gameVariant" to variant.name,
                    "totalRounds" to totalRounds.coerceIn(1, 10),
                    "timerSeconds" to timerSeconds.coerceIn(0, 600),
                    "selectedRefereeId" to selectedRefereeId.ifBlank { REFEREE_AUTO },
                    "refereeName" to refereeName.take(40),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$code")
        }
    }

    suspend fun updateOwnPlayerProfile(
        roomCode: String,
        entry: OnlinePlayerEntryDoc,
    ): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        try {
            db.collection("online_rooms").document(code).update(
                mapOf(
                    "players.${entry.uid}" to entry.toMap(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$code")
        }
    }

    suspend fun startOnlineRound(
        roomCode: String,
        roundNumber: Int,
        totalRounds: Int,
        targetLetter: String,
        secondaryTargetLetter: String?,
        timerSeconds: Int,
        variant: GameVariant,
        selectedRefereeId: String,
        refereeName: String,
        playersMap: Map<String, OnlinePlayerEntryDoc>,
    ): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        val resetPlayers = playersMap.mapValues { (_, p) ->
            p.copy(
                answers = emptyMap(),
                lastRoundScore = 0,
                submittedRound = 0,
            ).toMap()
        }
        try {
            db.collection("online_rooms").document(code).update(
                mapOf(
                    "status" to "playing",
                    "roundNumber" to roundNumber,
                    "totalRounds" to totalRounds.coerceIn(1, 10),
                    "targetLetter" to targetLetter.take(16),
                    "secondaryTargetLetter" to (secondaryTargetLetter ?: "").take(16),
                    "timerSeconds" to timerSeconds.coerceIn(0, 600),
                    "gameVariant" to variant.name,
                    "selectedRefereeId" to selectedRefereeId.ifBlank { REFEREE_AUTO },
                    "refereeName" to refereeName.take(40),
                    "stoppedByUid" to "",
                    "stoppedByName" to "",
                    "verdicts" to emptyMap<String, Boolean>(),
                    "players" to resetPlayers,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$code")
        }
    }

    suspend fun pressStop(
        roomCode: String,
        uid: String,
        displayName: String,
    ): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        try {
            db.collection("online_rooms").document(code).update(
                mapOf(
                    "stoppedByUid" to uid,
                    "stoppedByName" to displayName.take(40).ifBlank { "بازیکن" },
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: Exception) {
            // If another player already pressed STOP, Firestore rules reject duplicate stoppedByUid write cleanly
            handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$code")
        }
    }

    suspend fun submitPlayerAnswers(
        roomCode: String,
        entry: OnlinePlayerEntryDoc,
        roundNumber: Int,
        answers: Map<Category, String>,
    ): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        val filteredAnswers = answers.entries
            .filter { it.value.isNotBlank() }
            .associate { it.key.name to it.value.trim().take(80) }
        val updatedEntry = entry.copy(
            submittedRound = roundNumber,
            answers = filteredAnswers,
        )
        try {
            db.collection("online_rooms").document(code).update(
                mapOf(
                    "players.${entry.uid}" to updatedEntry.toMap(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$code")
        }
    }

    suspend fun transitionToResults(
        roomCode: String,
        updatedPlayers: Map<String, OnlinePlayerEntryDoc>,
    ): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        try {
            db.collection("online_rooms").document(code).update(
                mapOf(
                    "status" to "results",
                    "players" to updatedPlayers.mapValues { it.value.toMap() },
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$code")
        }
    }

    suspend fun updateVerdicts(
        roomCode: String,
        verdicts: Map<String, Boolean>,
    ): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        try {
            db.collection("online_rooms").document(code).update(
                mapOf(
                    "verdicts" to verdicts,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$code")
        }
    }

    suspend fun finishRoom(roomCode: String): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        try {
            db.collection("online_rooms").document(code).update(
                mapOf(
                    "status" to "finished",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$code")
        }
    }

    suspend fun resetRoomToWaiting(
        roomCode: String,
        playersMap: Map<String, OnlinePlayerEntryDoc>,
    ): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        val resetPlayers = playersMap.mapValues { (_, p) ->
            p.copy(
                totalScore = 0,
                lastRoundScore = 0,
                submittedRound = 0,
                answers = emptyMap(),
            ).toMap()
        }
        try {
            db.collection("online_rooms").document(code).update(
                mapOf(
                    "status" to "waiting",
                    "roundNumber" to 0,
                    "targetLetter" to "",
                    "secondaryTargetLetter" to "",
                    "stoppedByUid" to "",
                    "stoppedByName" to "",
                    "verdicts" to emptyMap<String, Boolean>(),
                    "players" to resetPlayers,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "online_rooms/$code")
        }
    }

    companion object {
        private val ROOM_CODE_REGEX = Regex("^[A-Z0-9]{6}$")
        private const val CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

        fun normalizeRoomCode(raw: String): String =
            raw.trim().uppercase().replace(Regex("[^A-Z0-9]"), "")

        fun generateRoomCode(): String {
            return buildString(6) {
                repeat(6) {
                    append(CODE_ALPHABET[Random.nextInt(CODE_ALPHABET.length)])
                }
            }
        }
    }
}
