package com.example.games

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import com.example.R
import com.example.model.AppLanguage
import com.example.ui.localization.tr
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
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
import java.security.MessageDigest

data class PlayGamesState(
    val isSignedIn: Boolean = false,
    val isChecking: Boolean = false,
    val playerDisplayName: String? = null,
    val playerId: String? = null,
    val syncedAchievementsCount: Int = 0,
    val statusMessage: String? = null,
    val configuredProjectId: String = "",
    val packageName: String = "",
    val signingSha1: String = "",
    val isPlayGamesAppInstalled: Boolean = true,
)

private data class PlayGamesDeviceMetadata(
    val projectId: String,
    val packageName: String,
    val signingSha1: String,
    val hasPlayGamesApp: Boolean,
    val hasPlayServices: Boolean,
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
    private var cachedMetadata: PlayGamesDeviceMetadata? = null

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    fun close() {
        scope.cancel()
    }

    private fun ensureSdkInitializedOnMain(appContext: Context) {
        if (sdkInitialized) return
        synchronized(this) {
            if (sdkInitialized) return
            runCatching {
                PlayGamesSdk.initialize(appContext)
                sdkInitialized = true
            }
        }
    }

    private fun readMetadata(context: Context): PlayGamesDeviceMetadata {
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
        val hasPlayServices = runCatching {
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(appContext) == ConnectionResult.SUCCESS
        }.getOrDefault(false)
        val sha1 = readSigningSha1(appContext, pkg)
        return PlayGamesDeviceMetadata(
            projectId = projectId,
            packageName = pkg,
            signingSha1 = sha1,
            hasPlayGamesApp = hasPlayGamesApp,
            hasPlayServices = hasPlayServices,
        ).also { cachedMetadata = it }
    }

    @Suppress("DEPRECATION")
    private fun readSigningSha1(appContext: Context, packageName: String): String {
        return runCatching {
            val pm = appContext.packageManager
            val certBytes: ByteArray? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                val signingInfo = info.signingInfo
                val sigs = if (signingInfo?.hasMultipleSigners() == true) {
                    signingInfo.apkContentsSigners
                } else {
                    signingInfo?.signingCertificateHistory
                }
                sigs?.firstOrNull()?.toByteArray()
            } else {
                val info = pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
                info.signatures?.firstOrNull()?.toByteArray()
            }
            if (certBytes == null) {
                ""
            } else {
                val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
                digest.joinToString(":") { "%02X".format(it) }
            }
        }.getOrDefault("")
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
            if (force) {
                cachedMetadata = null
            }
            val meta = readMetadata(appContext)
            if (!force && !meta.hasPlayGamesApp && !meta.hasPlayServices) {
                hasCompletedInitialAutoCheck = true
                _state.update {
                    it.copy(
                        isSignedIn = false,
                        isChecking = false,
                        playerDisplayName = null,
                        playerId = null,
                        configuredProjectId = meta.projectId,
                        packageName = meta.packageName,
                        signingSha1 = meta.signingSha1,
                        isPlayGamesAppInstalled = false,
                    )
                }
                return@launch
            }

            withContext(Dispatchers.Main) {
                if (activity.isFinishing || activity.isDestroyed) {
                    _state.update { it.copy(isChecking = false) }
                    return@withContext
                }
                _state.update {
                    it.copy(
                        configuredProjectId = meta.projectId,
                        packageName = meta.packageName,
                        signingSha1 = meta.signingSha1,
                        isPlayGamesAppInstalled = meta.hasPlayGamesApp,
                    )
                }
                ensureSdkInitializedOnMain(appContext)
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
            cachedMetadata = null
            val meta = readMetadata(appContext)

            withContext(Dispatchers.Main) {
                _state.update {
                    it.copy(
                        configuredProjectId = meta.projectId,
                        packageName = meta.packageName,
                        signingSha1 = meta.signingSha1,
                        isPlayGamesAppInstalled = meta.hasPlayGamesApp,
                    )
                }

                if (meta.projectId.isBlank() || !meta.projectId.all(Char::isDigit)) {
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

                if (activity.isFinishing || activity.isDestroyed) {
                    _state.update { it.copy(isChecking = false) }
                    return@withContext
                }

                ensureSdkInitializedOnMain(appContext)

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
                                meta = meta,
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
                }.onFailure { err ->
                    val detail = err.localizedMessage?.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                    _state.update {
                        it.copy(
                            isSignedIn = false,
                            isChecking = false,
                            statusMessage = tr(
                                language,
                                "اتصال به گوگل پلی گیمز انجام نشد$detail. مطمئن شوید Google Play Services و Play Games روی دستگاه فعال و به‌روز هستند.",
                                "Could not launch Google Play Games sign-in$detail. Ensure Google Play Services and Play Games are enabled and updated.",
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
        meta: PlayGamesDeviceMetadata,
        language: AppLanguage,
    ): String {
        val apiException = exception as? ApiException
        val statusCode = apiException?.statusCode
        val shaHintFa = meta.signingSha1.takeIf { it.isNotBlank() }?.let { "\nSHA-1 فعلی: $it" }.orEmpty()
        val shaHintEn = meta.signingSha1.takeIf { it.isNotBlank() }?.let { "\nCurrent SHA-1: $it" }.orEmpty()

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

            ConnectionResult.SERVICE_MISSING,
            CommonStatusCodes.SERVICE_VERSION_UPDATE_REQUIRED,
            CommonStatusCodes.SERVICE_DISABLED -> tr(
                language,
                "سرویس Google Play Services یا اپلیکیشن Google Play Games نیاز به نصب یا به‌روزرسانی دارد (کد $statusCode).",
                "Google Play Services or Play Games needs installation or an update (code $statusCode).",
            )

            CommonStatusCodes.DEVELOPER_ERROR,
            GamesClientStatusCodes.APP_MISCONFIGURED -> tr(
                language,
                "عدم تطابق تنظیمات Play Console (کد $statusCode): شناسه بازی (${meta.projectId}) یا گواهی SHA-1 برای پکیج ${meta.packageName} در بخش Play Games Services ثبت و Publish نشده است.$shaHintFa",
                "Play Console misconfiguration (code $statusCode): Project ID (${meta.projectId}) or SHA-1 for ${meta.packageName} is not linked & published in Play Games Services.$shaHintEn",
            )

            GamesClientStatusCodes.LICENSE_CHECK_FAILED -> tr(
                language,
                "بررسی لایسنس ناموفق بود (کد $statusCode). برنامه را از مسیر تست یا انتشار گوگل پلی نصب کنید.",
                "License check failed (code $statusCode). Install the app via Google Play testing or release track.",
            )

            CommonStatusCodes.SIGN_IN_REQUIRED,
            10002 -> tr(
                language,
                "ورود انجام نشد (کد $statusCode). در Play Console بخش Play Games Services: شناسه بازی (${meta.projectId})، پکیج ${meta.packageName}، کلید SHA-1، ایمیل تسترها و دکمه Publish را بررسی کنید.$shaHintFa",
                "Sign-in failed (code $statusCode). Verify Project ID (${meta.projectId}), package ${meta.packageName}, SHA-1 credential, tester list, and Publish status in Play Console.$shaHintEn",
            )

            null -> {
                if (!meta.hasPlayGamesApp && !meta.hasPlayServices) {
                    tr(
                        language,
                        "اپلیکیشن Google Play Games یا Google Play Services روی این دستگاه فعال نیست.",
                        "Google Play Games or Google Play Services is not available on this device.",
                    )
                } else if (taskSucceeded) {
                    tr(
                        language,
                        "پاسخ تأیید هویت منفی بود (isAuthenticated=false). در Play Console -> Play Games Services بررسی کنید شناسه بازی (${meta.projectId}) و SHA-1 برای پکیج ${meta.packageName} ثبت و Publish شده باشد و اکانت شما پروفایل Play Games داشته باشد.$shaHintFa",
                        "Authentication returned false. Ensure Project ID (${meta.projectId}) and SHA-1 for ${meta.packageName} are linked & published in Play Console -> Play Games Services and the Google account has a Play Games profile.$shaHintEn",
                    )
                } else {
                    val detail = exception?.localizedMessage?.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                    tr(
                        language,
                        "اتصال به گوگل پلی گیمز انجام نشد$detail. شناسه بازی (${meta.projectId}) و SHA-1 پکیج ${meta.packageName} را در Play Console بررسی کنید.$shaHintFa",
                        "Could not connect to Google Play Games$detail. Verify Project ID (${meta.projectId}) and SHA-1 for ${meta.packageName} in Play Console.$shaHintEn",
                    )
                }
            }

            else -> tr(
                language,
                "اتصال به گوگل پلی گیمز انجام نشد (کد $statusCode). شناسه بازی (${meta.projectId}) و SHA-1 پکیج ${meta.packageName} را در Play Console بررسی کنید.$shaHintFa",
                "Could not sign in to Google Play Games (code $statusCode). Verify Project ID (${meta.projectId}) and SHA-1 for ${meta.packageName} in Play Console.$shaHintEn",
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
        ensureSdkInitializedOnMain(activity.applicationContext)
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
            cachedMetadata = null
            val meta = readMetadata(appContext)
            withContext(Dispatchers.Main) {
                if (activity.isFinishing || activity.isDestroyed) return@withContext
                _state.update {
                    it.copy(
                        configuredProjectId = meta.projectId,
                        packageName = meta.packageName,
                        signingSha1 = meta.signingSha1,
                        isPlayGamesAppInstalled = meta.hasPlayGamesApp,
                    )
                }
                ensureSdkInitializedOnMain(appContext)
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
                                            meta = meta,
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
