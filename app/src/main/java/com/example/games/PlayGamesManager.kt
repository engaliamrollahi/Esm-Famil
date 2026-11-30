package com.example.games

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import com.example.R
import com.example.model.AppLanguage
import com.example.ui.localization.tr
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.games.GamesClientStatusCodes
import com.google.android.gms.games.PlayGames
import com.google.android.gms.games.PlayGamesSdk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PlayGamesState(
    val isSignedIn: Boolean = false,
    val isChecking: Boolean = false,
    val playerDisplayName: String? = null,
    val playerId: String? = null,
    val syncedAchievementsCount: Int = 0,
    val statusMessage: String? = null,
    val configuredProjectId: String = "",
    val packageName: String = "",
    val isPlayGamesAppInstalled: Boolean = true,
)

class PlayGamesManager {
    private val _state = MutableStateFlow(PlayGamesState())
    val state: StateFlow<PlayGamesState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var lastAuthCheckElapsedMs: Long = 0L

    @Volatile
    private var hasCompletedInitialAutoCheck: Boolean = false

    @Volatile
    private var sdkInitialized: Boolean = false

    @Volatile
    private var cachedMetadata: Triple<String, String, Boolean>? = null

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    fun close() {
        scope.cancel()
    }

    private fun ensureSdkInitialized(appContext: Context) {
        if (sdkInitialized) return
        synchronized(this) {
            if (sdkInitialized) return
            runCatching {
                PlayGamesSdk.initialize(appContext)
                sdkInitialized = true
            }
        }
    }

    private fun readMetadata(context: Context): Triple<String, String, Boolean> {
        cachedMetadata?.let { return it }
        val appContext = context.applicationContext
        val projectId = runCatching {
            appContext.getString(R.string.game_services_project_id).trim()
        }.getOrDefault("")
        val pkg = appContext.packageName
        val hasPlayGamesApp = runCatching {
            appContext.packageManager.getPackageInfo("com.google.android.play.games", 0)
            true
        }.getOrDefault(false)
        return Triple(projectId, pkg, hasPlayGamesApp).also { cachedMetadata = it }
    }

    fun checkSignInStatus(
        activity: Activity,
        language: AppLanguage = AppLanguage.PERSIAN,
        force: Boolean = false,
    ) {
        val now = SystemClock.elapsedRealtime()
        if (!force) {
            if (_state.value.isChecking) return
            if (hasCompletedInitialAutoCheck && (now - lastAuthCheckElapsedMs) < AUTO_AUTH_COOLDOWN_MS) {
                return
            }
        }
        lastAuthCheckElapsedMs = now

        _state.update { it.copy(isChecking = true) }

        val appContext = activity.applicationContext
        scope.launch {
            val (projectId, pkg, hasPlayGamesApp) = readMetadata(appContext)
            if (!hasPlayGamesApp) {
                hasCompletedInitialAutoCheck = true
                _state.update {
                    it.copy(
                        isSignedIn = false,
                        isChecking = false,
                        playerDisplayName = null,
                        playerId = null,
                        configuredProjectId = projectId,
                        packageName = pkg,
                        isPlayGamesAppInstalled = false,
                    )
                }
                return@launch
            }

            ensureSdkInitialized(appContext)

            withContext(Dispatchers.Main) {
                if (activity.isFinishing || activity.isDestroyed) {
                    _state.update { it.copy(isChecking = false) }
                    return@withContext
                }
                _state.update {
                    it.copy(
                        configuredProjectId = projectId,
                        packageName = pkg,
                        isPlayGamesAppInstalled = true,
                    )
                }
                runCatching {
                    val signInClient = PlayGames.getGamesSignInClient(activity)
                    signInClient.isAuthenticated.addOnCompleteListener { task ->
                        hasCompletedInitialAutoCheck = true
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
                    hasCompletedInitialAutoCheck = true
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
        }
    }

    fun signIn(
        activity: Activity,
        unlockedAchievementIds: Set<String>,
        language: AppLanguage,
    ) {
        _state.update {
            it.copy(
                isChecking = true,
                statusMessage = null,
            )
        }

        val appContext = activity.applicationContext
        scope.launch {
            // Re-read fresh metadata on explicit user sign-in in case Play Games was just installed.
            cachedMetadata = null
            val (projectId, pkg, hasPlayGamesApp) = readMetadata(appContext)
            if (hasPlayGamesApp) {
                ensureSdkInitialized(appContext)
            }

            withContext(Dispatchers.Main) {
                _state.update {
                    it.copy(
                        configuredProjectId = projectId,
                        packageName = pkg,
                        isPlayGamesAppInstalled = hasPlayGamesApp,
                    )
                }

                if (projectId.isBlank() || !projectId.all(Char::isDigit)) {
                    _state.update {
                        it.copy(
                            isSignedIn = false,
                            isChecking = false,
                            statusMessage = tr(
                                language,
                                "شناسه عددی Play Games Services در پروژه تنظیم نشده است (PLAY_GAMES_PROJECT_ID).",
                                "Play Games Services numeric Project ID is not configured (PLAY_GAMES_PROJECT_ID).",
                            ),
                        )
                    }
                    return@withContext
                }

                if (!hasPlayGamesApp) {
                    _state.update {
                        it.copy(
                            isSignedIn = false,
                            isChecking = false,
                            statusMessage = tr(
                                language,
                                "اپلیکیشن Google Play Games روی دستگاه نصب نیست. لطفاً آن را از Google Play نصب یا به‌روزرسانی کنید.",
                                "Google Play Games app is not installed on this device. Please install or update it from Google Play.",
                            ),
                        )
                    }
                    return@withContext
                }

                if (activity.isFinishing || activity.isDestroyed) {
                    _state.update { it.copy(isChecking = false) }
                    return@withContext
                }

                runCatching {
                    val signInClient = PlayGames.getGamesSignInClient(activity)
                    signInClient.signIn().addOnCompleteListener { task ->
                        hasCompletedInitialAutoCheck = true
                        val authenticated = task.isSuccessful && task.result?.isAuthenticated == true
                        if (authenticated) {
                            fetchCurrentPlayer(activity)
                            syncUnlockedAchievements(activity, unlockedAchievementIds, language, showSuccessNotice = true)
                        } else {
                            val failureMessage = buildSignInFailureMessage(
                                exception = task.exception,
                                taskSucceeded = task.isSuccessful,
                                projectId = projectId,
                                packageName = pkg,
                                hasPlayGamesApp = hasPlayGamesApp,
                                language = language,
                            )
                            _state.update {
                                it.copy(
                                    isSignedIn = false,
                                    isChecking = false,
                                    statusMessage = failureMessage,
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
        }
    }

    private fun buildSignInFailureMessage(
        exception: Exception?,
        taskSucceeded: Boolean,
        projectId: String,
        packageName: String,
        hasPlayGamesApp: Boolean,
        language: AppLanguage,
    ): String {
        val apiException = exception as? ApiException
        val statusCode = apiException?.statusCode

        if (!hasPlayGamesApp) {
            return tr(
                language,
                "اپلیکیشن Google Play Games روی دستگاه نصب نیست. لطفاً آن را از Google Play نصب یا به‌روزرسانی کنید.",
                "Google Play Games app is not installed on this device. Please install or update it from Google Play.",
            )
        }

        return when (statusCode) {
            CommonStatusCodes.NETWORK_ERROR -> tr(
                language,
                "خطای شبکه (کد 7). اتصال اینترنت و دسترسی به سرویس‌های گوگل را بررسی کنید.",
                "Network error (code 7). Check your internet connection and access to Google services.",
            )

            CommonStatusCodes.CANCELED -> tr(
                language,
                "ورود به گوگل پلی گیمز توسط کاربر لغو شد.",
                "Google Play Games sign-in was canceled.",
            )

            CommonStatusCodes.DEVELOPER_ERROR,
            GamesClientStatusCodes.APP_MISCONFIGURED -> tr(
                language,
                "عدم تطابق تنظیمات Play Console (کد $statusCode): شناسه بازی ($projectId) یا گواهی SHA-1 برای پکیج $packageName در بخش Play Games Services ثبت/منتشر نشده است.",
                "Play Console misconfiguration (code $statusCode): Project ID ($projectId) or SHA-1 fingerprint for $packageName is not linked/published in Play Games Services.",
            )

            GamesClientStatusCodes.LICENSE_CHECK_FAILED -> tr(
                language,
                "بررسی لایسنس ناموفق بود (کد $statusCode). برنامه را از مسیر تست یا انتشار گوگل پلی نصب کنید.",
                "License check failed (code $statusCode). Install the app via Google Play testing or release track.",
            )

            CommonStatusCodes.SIGN_IN_REQUIRED,
            10002 -> tr(
                language,
                "ورود انجام نشد (کد $statusCode). در Play Console بخش Play Games Services: شناسه بازی ($projectId)، پکیج $packageName، کلید SHA-1، ایمیل تسترها و دکمه Publish را بررسی کنید.",
                "Sign-in failed (code $statusCode). Verify Project ID ($projectId), package $packageName, SHA-1 credential, tester list, and Publish status in Play Console.",
            )

            null -> {
                if (taskSucceeded) {
                    tr(
                        language,
                        "پاسخ تأیید هویت منفی بود (isAuthenticated=false). بررسی کنید شناسه بازی ($projectId) و SHA-1 برای پکیج $packageName در Play Console -> Play Games Services ثبت و Publish شده باشد و کاربر پروفایل Play Games داشته باشد.",
                        "Authentication returned false. Ensure Project ID ($projectId) and SHA-1 for $packageName are linked & published in Play Console -> Play Games Services and the account has a Play Games profile.",
                    )
                } else {
                    val detail = exception?.localizedMessage?.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                    tr(
                        language,
                        "اتصال به گوگل پلی گیمز انجام نشد$detail. شناسه بازی ($projectId) و SHA-1 پکیج $packageName را در Play Console بررسی کنید.",
                        "Could not connect to Google Play Games$detail. Verify Project ID ($projectId) and SHA-1 for $packageName in Play Console.",
                    )
                }
            }

            else -> tr(
                language,
                "اتصال به گوگل پلی گیمز انجام نشد (کد $statusCode). شناسه بازی ($projectId) و SHA-1 پکیج $packageName را در Play Console بررسی کنید.",
                "Could not sign in to Google Play Games (code $statusCode). Verify Project ID ($projectId) and SHA-1 for $packageName in Play Console.",
            )
        }
    }

    private fun fetchCurrentPlayer(activity: Activity) {
        if (activity.isFinishing || activity.isDestroyed) {
            _state.update { it.copy(isSignedIn = true, isChecking = false) }
            return
        }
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
        if (activity.isFinishing || activity.isDestroyed) return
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
        val appContext = activity.applicationContext
        scope.launch {
            val (projectId, pkg, hasPlayGamesApp) = readMetadata(appContext)
            if (hasPlayGamesApp) {
                ensureSdkInitialized(appContext)
            }
            withContext(Dispatchers.Main) {
                if (!hasPlayGamesApp) {
                    _state.update {
                        it.copy(
                            isPlayGamesAppInstalled = false,
                            statusMessage = buildSignInFailureMessage(
                                exception = null,
                                taskSucceeded = false,
                                projectId = projectId,
                                packageName = pkg,
                                hasPlayGamesApp = false,
                                language = language,
                            ),
                        )
                    }
                    return@withContext
                }
                if (activity.isFinishing || activity.isDestroyed) return@withContext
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
                                        statusMessage = buildSignInFailureMessage(
                                            exception = exception,
                                            taskSucceeded = false,
                                            projectId = projectId,
                                            packageName = pkg,
                                            hasPlayGamesApp = hasPlayGamesApp,
                                            language = language,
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
    }

    companion object {
        private const val AUTO_AUTH_COOLDOWN_MS = 300_000L
    }
}
