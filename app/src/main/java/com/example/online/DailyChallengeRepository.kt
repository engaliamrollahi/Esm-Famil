package com.example.online

import android.content.Context
import com.example.R
import com.example.model.DailyChallengeSubmission
import com.example.model.DailyLeaderboardEntry
import com.example.model.PlayerAvatar
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class DailyChallengeRepository(context: Context) {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.getString(R.string.firestore_database_id)
    )

    suspend fun submitDailyEntry(
        uid: String,
        displayName: String,
        avatar: PlayerAvatar,
        photoUrl: String,
        customPhotoBase64: String,
        submission: DailyChallengeSubmission,
    ): Result<Unit> = runCatching {
        val docPath = "daily_leaderboard/${submission.dateKey}/entries/$uid"
        val docRef = db.collection("daily_leaderboard")
            .document(submission.dateKey)
            .collection("entries")
            .document(uid)

        val existing = try {
            docRef.get().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
        }

        val normalizedCats = submission.categoryIds.take(5).let { list ->
            if (list.size == 5) list else listOf("boy_name", "girl_name", "food", "city", "animal")
        }

        if (existing.exists()) {
            val prevScore = existing.getLong("score")?.toInt() ?: 0
            val prevElapsed = existing.getLong("elapsedSeconds")?.toInt() ?: Int.MAX_VALUE
            val shouldUpdateScore = submission.score > prevScore ||
                (submission.score == prevScore && submission.elapsedSeconds < prevElapsed)

            val bestScore = if (shouldUpdateScore) submission.score else prevScore
            val bestElapsed = if (shouldUpdateScore) submission.elapsedSeconds else prevElapsed
            val bestValid = if (shouldUpdateScore) {
                submission.validCount
            } else {
                existing.getLong("validCount")?.toInt() ?: submission.validCount
            }

            val updateMap = hashMapOf<String, Any>(
                "userId" to uid,
                "dateKey" to submission.dateKey,
                "displayName" to displayName.take(40).ifBlank { "بازیکن" },
                "avatarId" to avatar.name.take(32),
                "photoUrl" to photoUrl.take(512),
                "customPhotoBase64" to customPhotoBase64.take(24000),
                "targetLetter" to submission.targetLetter.take(8),
                "categoryIds" to normalizedCats,
                "score" to bestScore.coerceIn(0, 500),
                "validCount" to bestValid.coerceIn(0, 5),
                "elapsedSeconds" to bestElapsed.coerceIn(0, 600),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            existing.getTimestamp("createdAt")?.let { updateMap["createdAt"] = it }

            try {
                docRef.update(updateMap).await()
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, docPath)
            }
        } else {
            val createMap = hashMapOf<String, Any>(
                "userId" to uid,
                "dateKey" to submission.dateKey,
                "displayName" to displayName.take(40).ifBlank { "بازیکن" },
                "avatarId" to avatar.name.take(32),
                "photoUrl" to photoUrl.take(512),
                "customPhotoBase64" to customPhotoBase64.take(24000),
                "targetLetter" to submission.targetLetter.take(8),
                "categoryIds" to normalizedCats,
                "score" to submission.score.coerceIn(0, 500),
                "validCount" to submission.validCount.coerceIn(0, 5),
                "elapsedSeconds" to submission.elapsedSeconds.coerceIn(0, 600),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            try {
                docRef.set(createMap).await()
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, docPath)
            }
        }
    }

    suspend fun fetchDailyLeaderboard(dateKey: String): Result<List<DailyLeaderboardEntry>> = runCatching {
        val collectionPath = "daily_leaderboard/$dateKey/entries"
        val snap = try {
            db.collection("daily_leaderboard")
                .document(dateKey)
                .collection("entries")
                .orderBy("score", Query.Direction.DESCENDING)
                .limit(100)
                .get()
                .await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, collectionPath)
        }

        val entries = snap.documents.mapNotNull { doc ->
            val userId = doc.getString("userId")?.takeIf { it.isNotBlank() } ?: doc.id
            val avatar = runCatching {
                PlayerAvatar.valueOf(doc.getString("avatarId") ?: PlayerAvatar.PEN_MASTER.name)
            }.getOrDefault(PlayerAvatar.PEN_MASTER)
            DailyLeaderboardEntry(
                userId = userId,
                displayName = doc.getString("displayName").orEmpty().ifBlank { "بازیکن" },
                avatar = avatar,
                photoUrl = doc.getString("photoUrl").orEmpty(),
                customPhotoBase64 = doc.getString("customPhotoBase64").orEmpty(),
                dateKey = doc.getString("dateKey").orEmpty().ifBlank { dateKey },
                targetLetter = doc.getString("targetLetter").orEmpty(),
                score = doc.getLong("score")?.toInt() ?: 0,
                validCount = doc.getLong("validCount")?.toInt() ?: 0,
                elapsedSeconds = doc.getLong("elapsedSeconds")?.toInt() ?: 0,
                updatedAtMs = doc.getTimestamp("updatedAt")?.toDate()?.time ?: 0L,
                isLocalPending = false,
            )
        }

        entries.sortedWith(
            compareByDescending<DailyLeaderboardEntry> { it.score }
                .thenBy { it.elapsedSeconds }
                .thenBy { it.updatedAtMs }
        ).mapIndexed { index, entry ->
            entry.copy(rank = index + 1)
        }
    }
}
