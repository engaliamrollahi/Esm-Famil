package com.example.data

import android.content.Context
import com.example.R
import com.example.model.Category
import com.example.model.OnlineRoom
import com.example.model.OnlineRoomStatus
import com.example.model.OnlineUserProfile
import com.example.model.PlayerAvatar
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class OnlineRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("برای بازی آنلاین ابتدا با حساب گوگل وارد شوید.")
        }
        return uid
    }

    fun observeUserProfile(userId: String): Flow<OnlineUserProfile?> = flow {
        val uid = requireUserId()
        require(uid == userId && userId.isNotBlank()) { "شناسه کاربر نامعتبر است." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        OnlineUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(displayName: String, avatar: PlayerAvatar): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().ifEmpty { "بازیکن" }.take(40)
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "avatarId" to avatar.name,
                    "onlineScore" to 0L,
                    "onlineWins" to 0L,
                    "onlineGames" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "avatarId" to avatar.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordOnlineMatchStats(
        userId: String,
        scoreEarned: Int,
        won: Boolean,
    ): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "کاربر تغییر کرده است." }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "onlineScore" to FieldValue.increment(scoreEarned.coerceAtLeast(0).toLong()),
                    "onlineWins" to FieldValue.increment(if (won) 1L else 0L),
                    "onlineGames" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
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

    fun observePublicWaitingRooms(currentUserId: String): Flow<List<OnlineRoom>> = flow {
        val uid = requireUserId()
        require(uid == currentUserId && currentUserId.isNotBlank())
        val path = "online_rooms"
        emitAll(
            db.collection("online_rooms")
                .whereEqualTo("publicRoom", true)
                .whereEqualTo("status", OnlineRoomStatus.WAITING.wireValue)
                .limit(15)
                .snapshots()
                .map { querySnapshot ->
                    querySnapshot.toObjects(
                        OnlineRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).filter { room ->
                        room.participantUids.size < 2 && room.hostUid != uid
                    }.sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRoom(roomCode: String): Flow<OnlineRoom?> = flow {
        val uid = requireUserId()
        val normalizedCode = roomCode.trim().uppercase()
        require(ROOM_CODE_REGEX.matches(normalizedCode)) { "کد اتاق نامعتبر است." }
        val path = "online_rooms/$normalizedCode"
        emitAll(
            db.collection("online_rooms").document(normalizedCode)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        OnlineRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createRoom(
        hostName: String,
        hostAvatar: PlayerAvatar,
        publicRoom: Boolean,
        totalRounds: Int,
        timerSeconds: Int,
        firstLetter: String,
    ): Result<String> {
        var docPath = "online_rooms"
        return try {
            val uid = requireUserId()
            val safeName = hostName.trim().ifEmpty { "بازیکن" }.take(40)
            val safeRounds = totalRounds.coerceIn(1, 5).toLong()
            val safeTimer = timerSeconds.coerceIn(0, 300).toLong()
            val safeLetter = firstLetter.ifBlank { "م" }.take(4)

            repeat(4) {
                val code = generateRoomCode()
                val docRef = db.collection("online_rooms").document(code)
                docPath = docRef.path
                val snap = docRef.get().await()
                if (!snap.exists()) {
                    val payload = mapOf(
                        "hostUid" to uid,
                        "hostName" to safeName,
                        "hostAvatar" to hostAvatar.name,
                        "participantUids" to listOf(uid),
                        "publicRoom" to publicRoom,
                        "status" to OnlineRoomStatus.WAITING.wireValue,
                        "totalRounds" to safeRounds,
                        "timerSeconds" to safeTimer,
                        "roundNumber" to 1L,
                        "targetLetter" to safeLetter,
                        "stopPressedRound" to 0L,
                        "hostAnswersRound" to 0L,
                        "hostAnswers" to emptyMap<String, String>(),
                        "guestAnswersRound" to 0L,
                        "guestAnswers" to emptyMap<String, String>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    docRef.set(payload).await()
                    return Result.success(code)
                }
            }
            Result.failure(IllegalStateException("خطا در تولید کد یکتا برای اتاق؛ دوباره تلاش کنید."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinRoom(
        rawCode: String,
        guestName: String,
        guestAvatar: PlayerAvatar,
    ): Result<OnlineRoom> {
        val code = rawCode.trim().uppercase()
        var docPath = "online_rooms/$code"
        return try {
            val uid = requireUserId()
            if (!ROOM_CODE_REGEX.matches(code)) {
                return Result.failure(IllegalArgumentException("کد اتاق باید ۶ حرف انگلیسی یا عدد باشد."))
            }
            val docRef = db.collection("online_rooms").document(code)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            val room = snapshot.toObject(
                OnlineRoom::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ) ?: return Result.failure(IllegalStateException("اتاقی با این کد پیدا نشد."))

            if (room.hostUid == uid) {
                return Result.failure(IllegalStateException("شما خودتان سازنده این اتاق هستید."))
            }
            if (room.roomStatus != OnlineRoomStatus.WAITING || room.participantUids.size >= 2 || room.guestUid != null) {
                return Result.failure(IllegalStateException("این اتاق پر شده یا بازی آن قبلاً شروع شده است."))
            }

            val safeGuestName = guestName.trim().ifEmpty { "بازیکن مهمان" }.take(40)
            docRef.update(
                mapOf(
                    "guestUid" to uid,
                    "guestName" to safeGuestName,
                    "guestAvatar" to guestAvatar.name,
                    "participantUids" to listOf(room.hostUid, uid),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            Result.success(
                room.copy(
                    guestUid = uid,
                    guestName = safeGuestName,
                    guestAvatar = guestAvatar.name,
                    participantUids = listOf(room.hostUid, uid),
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun startRound(
        roomCode: String,
        roundNumber: Int,
        totalRounds: Int,
        timerSeconds: Int,
        targetLetter: String,
    ): Result<Unit> {
        val code = roomCode.trim().uppercase()
        val docPath = "online_rooms/$code"
        return try {
            requireUserId()
            require(ROOM_CODE_REGEX.matches(code))
            val safeRounds = totalRounds.coerceIn(1, 5).toLong()
            val safeRound = roundNumber.coerceIn(1, totalRounds.coerceIn(1, 5)).toLong()
            val safeTimer = timerSeconds.coerceIn(0, 300).toLong()
            val safeLetter = targetLetter.ifBlank { "م" }.take(4)

            db.collection("online_rooms").document(code).update(
                mapOf(
                    "status" to OnlineRoomStatus.PLAYING.wireValue,
                    "totalRounds" to safeRounds,
                    "timerSeconds" to safeTimer,
                    "roundNumber" to safeRound,
                    "targetLetter" to safeLetter,
                    "stopPressedRound" to 0L,
                    "stopPressedBy" to FieldValue.delete(),
                    "hostAnswersRound" to 0L,
                    "hostAnswers" to emptyMap<String, String>(),
                    "guestAnswersRound" to 0L,
                    "guestAnswers" to emptyMap<String, String>(),
                    "updatedAt" to FieldValue.serverTimestamp(),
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

    suspend fun pressStop(roomCode: String, roundNumber: Int): Result<Unit> {
        val code = roomCode.trim().uppercase()
        val docPath = "online_rooms/$code"
        return try {
            val uid = requireUserId()
            require(ROOM_CODE_REGEX.matches(code))
            db.collection("online_rooms").document(code).update(
                mapOf(
                    "stopPressedRound" to roundNumber.coerceIn(1, 5).toLong(),
                    "stopPressedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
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

    suspend fun submitAnswers(
        roomCode: String,
        isHost: Boolean,
        roundNumber: Int,
        answers: Map<Category, String>,
    ): Result<Unit> {
        val code = roomCode.trim().uppercase()
        val docPath = "online_rooms/$code"
        return try {
            requireUserId()
            require(ROOM_CODE_REGEX.matches(code))
            val sanitizedAnswers = answers
                .mapKeys { it.key.id }
                .mapValues { it.value.trim().take(60) }
                .filterValues { it.isNotEmpty() }

            val updates = if (isHost) {
                mapOf(
                    "hostAnswersRound" to roundNumber.coerceIn(1, 5).toLong(),
                    "hostAnswers" to sanitizedAnswers,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            } else {
                mapOf(
                    "guestAnswersRound" to roundNumber.coerceIn(1, 5).toLong(),
                    "guestAnswers" to sanitizedAnswers,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            }

            db.collection("online_rooms").document(code).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markRoundOutcome(roomCode: String, isFinished: Boolean): Result<Unit> {
        val code = roomCode.trim().uppercase()
        val docPath = "online_rooms/$code"
        return try {
            requireUserId()
            require(ROOM_CODE_REGEX.matches(code))
            val nextStatus = if (isFinished) {
                OnlineRoomStatus.FINISHED.wireValue
            } else {
                OnlineRoomStatus.ROUND_RESULT.wireValue
            }
            db.collection("online_rooms").document(code).update(
                mapOf(
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp(),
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

    suspend fun abandonRoom(roomCode: String): Result<Unit> {
        val code = roomCode.trim().uppercase()
        val docPath = "online_rooms/$code"
        return try {
            requireUserId()
            if (!ROOM_CODE_REGEX.matches(code)) return Result.success(Unit)
            db.collection("online_rooms").document(code).update(
                mapOf(
                    "status" to OnlineRoomStatus.ABANDONED.wireValue,
                    "updatedAt" to FieldValue.serverTimestamp(),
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

    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString(6) {
            repeat(6) { append(chars[Random.nextInt(chars.length)]) }
        }
    }

    companion object {
        val ROOM_CODE_REGEX = Regex("^[A-Z0-9]{6}$")
    }
}
