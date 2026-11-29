package com.example.games

import android.app.Activity
import android.content.Intent
import com.example.model.AppLanguage
import com.example.ui.localization.tr
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.games.GamesClientStatusCodes
import com.google.android.gms.games.PlayGames
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PlayGamesState(
    val isSignedIn: Boolean = false,
    val isChecking: Boolean = false,
    val playerDisplayName: String? = null,
    val playerId: String? = null,
    val syncedAchievementsCount: Int = 0,
    val statusMessage: String? = null,
)

class PlayGamesManager {
    private val _state = MutableStateFlow(PlayGamesState())
    val state: StateFlow<PlayGamesState> = _state.asStateFlow()

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    fun checkSignInStatus(activity: Activity, language: AppLanguage = AppLanguage.PERSIAN) {
        _state.update { it.copy(isChecking = true) }
        runCatching {
            val signInClient = PlayGames.getGamesSignInClient(activity)
            signInClient.isAuthenticated.addOnCompleteListener { task ->
                val authenticated = task.isSuccessful && task.result?.isAuthenticated == true
                if (authenticated) {
                    fetchCurrentPlayer(activity)
                } else {
                    _state.update {
                        it.copy(
                            isSignedIn = false,
                            isChecking = false,
                            playerDisplayName = null,
                            playerId = null,
                        )
                    }
                }
            }
        }.onFailure {
            _state.update {
                it.copy(
                    isSignedIn = false,
                    isChecking = false,
                    statusMessage = tr(
                        language,
                        "سرویس گوگل پلی گیمز در این دستگاه در دسترس نیست.",
                        "Google Play Games Services is unavailable on this device.",
                    ),
                )
            }
        }
    }

    fun signIn(
        activity: Activity,
        unlockedAchievementIds: Set<String>,
        language: AppLanguage,
    ) {
        _state.update { it.copy(isChecking = true, statusMessage = null) }
        runCatching {
            val signInClient = PlayGames.getGamesSignInClient(activity)
            signInClient.signIn().addOnCompleteListener { task ->
                val authenticated = task.isSuccessful && task.result?.isAuthenticated == true
                if (authenticated) {
                    fetchCurrentPlayer(activity)
                    syncUnlockedAchievements(activity, unlockedAchievementIds, language, showSuccessNotice = true)
                } else {
                    val detail = (task.exception as? ApiException)?.statusCode?.let { code ->
                        " (کد $code)"
                    }.orEmpty()
                    _state.update {
                        it.copy(
                            isSignedIn = false,
                            isChecking = false,
                            statusMessage = tr(
                                language,
                                "اتصال به گوگل پلی گیمز انجام نشد$detail. از نصب بودن Play Games و ثبت شناسه بازی در Play Console مطمئن شوید.",
                                "Could not sign in to Google Play Games$detail. Ensure Play Games is installed and linked in Play Console.",
                            ),
                        )
                    }
                }
            }
        }.onFailure {
            _state.update {
                it.copy(
                    isSignedIn = false,
                    isChecking = false,
                    statusMessage = tr(
                        language,
                        "اتصال به گوگل پلی گیمز در این محیط امکان‌پذیر نیست.",
                        "Google Play Games sign-in is unavailable in this environment.",
                    ),
                )
            }
        }
    }

    private fun fetchCurrentPlayer(activity: Activity) {
        runCatching {
            PlayGames.getPlayersClient(activity).currentPlayer.addOnCompleteListener { playerTask ->
                val player = if (playerTask.isSuccessful) playerTask.result else null
                _state.update {
                    it.copy(
                        isSignedIn = true,
                        isChecking = false,
                        playerDisplayName = player?.displayName,
                        playerId = player?.playerId,
                    )
                }
            }
        }.onFailure {
            _state.update {
                it.copy(
                    isSignedIn = true,
                    isChecking = false,
                )
            }
        }
    }

    fun syncUnlockedAchievements(
        activity: Activity,
        unlockedAchievementIds: Set<String>,
        language: AppLanguage,
        showSuccessNotice: Boolean = false,
    ) {
        if (!_state.value.isSignedIn && !showSuccessNotice) return
        runCatching {
            val client = PlayGames.getAchievementsClient(activity)
            var pushedCount = 0
            for (localId in unlockedAchievementIds) {
                val resId = activity.resources.getIdentifier(
                    "pgs_ach_$localId",
                    "string",
                    activity.packageName,
                )
                if (resId != 0) {
                    val pgsId = activity.getString(resId)
                    if (pgsId.isNotBlank() && !pgsId.startsWith("REPLACE_")) {
                        client.unlock(pgsId)
                        pushedCount += 1
                    }
                }
            }
            _state.update {
                it.copy(
                    syncedAchievementsCount = unlockedAchievementIds.size,
                    statusMessage = if (showSuccessNotice) {
                        if (pushedCount > 0) {
                            tr(
                                language,
                                "$pushedCount اچیومنت با گوگل پلی گیمز همگام‌سازی شد.",
                                "Synced $pushedCount achievements with Google Play Games.",
                            )
                        } else {
                            tr(
                                language,
                                "حساب گوگل پلی گیمز متصل شد (${unlockedAchievementIds.size} اچیومنت آماده همگام‌سازی).",
                                "Connected to Google Play Games (${unlockedAchievementIds.size} achievements tracked locally).",
                            )
                        }
                    } else {
                        it.statusMessage
                    },
                )
            }
        }
    }

    fun openPlayGamesAchievementsUi(
        activity: Activity,
        unlockedAchievementIds: Set<String>,
        language: AppLanguage,
        onLaunchIntent: (Intent) -> Unit,
    ) {
        runCatching {
            PlayGames.getAchievementsClient(activity)
                .achievementsIntent
                .addOnSuccessListener { intent ->
                    onLaunchIntent(intent)
                }
                .addOnFailureListener { exception ->
                    val statusCode = (exception as? ApiException)?.statusCode
                    if (statusCode == GamesClientStatusCodes.SIGN_IN_REQUIRED) {
                        signIn(activity, unlockedAchievementIds, language)
                    } else {
                        _state.update {
                            it.copy(
                                statusMessage = tr(
                                    language,
                                    "برای باز شدن نمای گوگل پلی گیمز، ابتدا به حساب Play Games متصل شوید و شناسه اچیومنت‌ها را در کنسول ثبت کنید.",
                                    "Sign in to Play Games and link your console achievement IDs to open the Play Games overlay.",
                                ),
                            )
                        }
                    }
                }
        }.onFailure {
            _state.update {
                it.copy(
                    statusMessage = tr(
                        language,
                        "سرویس گوگل پلی گیمز در این دستگاه آماده نیست.",
                        "Google Play Games Services is not ready on this device.",
                    ),
                )
            }
        }
    }
}
