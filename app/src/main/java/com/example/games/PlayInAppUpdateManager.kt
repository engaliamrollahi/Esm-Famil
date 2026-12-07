package com.example.games

import android.app.Activity
import android.content.Context
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.example.BuildConfig
import com.example.model.AppLanguage
import com.example.ui.localization.formatDigits
import com.example.ui.localization.tr
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallException
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallErrorCode
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

enum class PlayInAppUpdateStatus {
    IDLE,
    CHECKING,
    UP_TO_DATE,
    AVAILABLE,
    DOWNLOADING,
    DOWNLOADED,
    INSTALLING,
    UNAVAILABLE,
    FAILED,
}

data class PlayInAppUpdateState(
    val status: PlayInAppUpdateStatus = PlayInAppUpdateStatus.IDLE,
    val currentVersionCode: Int = BuildConfig.VERSION_CODE,
    val availableVersionCode: Int? = null,
    val bytesDownloaded: Long = 0L,
    val totalBytesToDownload: Long = 0L,
    val isFlexibleAllowed: Boolean = false,
    val isImmediateAllowed: Boolean = false,
    val clientVersionStalenessDays: Int? = null,
    val updatePriority: Int = 0,
    val statusMessage: String? = null,
) {
    val isBusy: Boolean
        get() = status == PlayInAppUpdateStatus.CHECKING ||
            status == PlayInAppUpdateStatus.DOWNLOADING ||
            status == PlayInAppUpdateStatus.INSTALLING

    val isReadyToInstall: Boolean
        get() = status == PlayInAppUpdateStatus.DOWNLOADED

    val hasPendingUpdate: Boolean
        get() = status == PlayInAppUpdateStatus.AVAILABLE ||
            status == PlayInAppUpdateStatus.DOWNLOADING ||
            status == PlayInAppUpdateStatus.DOWNLOADED

    fun downloadProgressFraction(): Float = when {
        status == PlayInAppUpdateStatus.DOWNLOADED || status == PlayInAppUpdateStatus.INSTALLING -> 1f
        totalBytesToDownload > 0L -> (bytesDownloaded.toFloat() / totalBytesToDownload.toFloat()).coerceIn(0f, 1f)
        else -> 0f
    }

    fun downloadProgressPercent(): Int = (downloadProgressFraction() * 100f).toInt().coerceIn(0, 100)

    fun formattedPatchProgress(language: AppLanguage): String {
        val total = totalBytesToDownload.coerceAtLeast(0L)
        val downloaded = bytesDownloaded.coerceAtLeast(0L)
        return when {
            status == PlayInAppUpdateStatus.DOWNLOADED && total > 0L -> {
                val totalLabel = PlayInAppUpdateManager.formatBytesAsMb(total, language)
                tr(
                    language,
                    "پچ آماده نصب ($totalLabel)",
                    "Patch ready to install ($totalLabel)",
                )
            }
            status == PlayInAppUpdateStatus.DOWNLOADING && total > 0L -> {
                val dlLabel = PlayInAppUpdateManager.formatBytesAsMb(downloaded, language, includeUnit = false)
                val totalLabel = PlayInAppUpdateManager.formatBytesAsMb(total, language)
                val pct = formatDigits(downloadProgressPercent().toString(), language)
                tr(
                    language,
                    "$dlLabel از $totalLabel ($pct٪)",
                    "$dlLabel / $totalLabel ($pct%)",
                )
            }
            total > 0L -> {
                val totalLabel = PlayInAppUpdateManager.formatBytesAsMb(total, language)
                tr(
                    language,
                    "حجم پچ تفاضلی گوگل‌پلی: $totalLabel",
                    "Play delta patch size: $totalLabel",
                )
            }
            else -> ""
        }
    }
}

class PlayInAppUpdateManager(
    private val appContext: Context,
) {
    private val _state = MutableStateFlow(PlayInAppUpdateState())
    val state: StateFlow<PlayInAppUpdateState> = _state.asStateFlow()

    @Volatile
    private var appUpdateManager: AppUpdateManager? = null

    @Volatile
    private var listenerRegistered: Boolean = false

    @Volatile
    private var latestAppUpdateInfo: AppUpdateInfo? = null

    private val installStateListener = InstallStateUpdatedListener { installState ->
        when (installState.installStatus()) {
            InstallStatus.PENDING -> {
                _state.update {
                    it.copy(
                        status = PlayInAppUpdateStatus.DOWNLOADING,
                        bytesDownloaded = installState.bytesDownloaded(),
                        totalBytesToDownload = installState.totalBytesToDownload().coerceAtLeast(it.totalBytesToDownload),
                        statusMessage = null,
                    )
                }
            }
            InstallStatus.DOWNLOADING -> {
                _state.update {
                    it.copy(
                        status = PlayInAppUpdateStatus.DOWNLOADING,
                        bytesDownloaded = installState.bytesDownloaded(),
                        totalBytesToDownload = installState.totalBytesToDownload().coerceAtLeast(it.totalBytesToDownload),
                        statusMessage = null,
                    )
                }
            }
            InstallStatus.DOWNLOADED -> {
                _state.update {
                    it.copy(
                        status = PlayInAppUpdateStatus.DOWNLOADED,
                        bytesDownloaded = it.totalBytesToDownload.takeIf { total -> total > 0L } ?: it.bytesDownloaded,
                        statusMessage = null,
                    )
                }
            }
            InstallStatus.INSTALLING -> {
                _state.update {
                    it.copy(status = PlayInAppUpdateStatus.INSTALLING, statusMessage = null)
                }
            }
            InstallStatus.INSTALLED -> {
                latestAppUpdateInfo = null
                _state.update {
                    it.copy(
                        status = PlayInAppUpdateStatus.UP_TO_DATE,
                        availableVersionCode = null,
                        bytesDownloaded = 0L,
                        totalBytesToDownload = 0L,
                        statusMessage = null,
                    )
                }
            }
            InstallStatus.CANCELED -> {
                _state.update {
                    it.copy(
                        status = if (latestAppUpdateInfo != null) {
                            PlayInAppUpdateStatus.AVAILABLE
                        } else {
                            PlayInAppUpdateStatus.IDLE
                        },
                        bytesDownloaded = 0L,
                    )
                }
            }
            InstallStatus.FAILED -> {
                val code = installState.installErrorCode()
                _state.update {
                    it.copy(
                        status = PlayInAppUpdateStatus.FAILED,
                        statusMessage = "Play update install failed (code $code).",
                    )
                }
            }
            else -> Unit
        }
    }

    private fun getOrCreateManager(): AppUpdateManager? {
        appUpdateManager?.let { manager ->
            if (!listenerRegistered) {
                runCatching {
                    manager.registerListener(installStateListener)
                    listenerRegistered = true
                }
            }
            return manager
        }
        return synchronized(this) {
            appUpdateManager?.let { return@synchronized it }
            runCatching {
                AppUpdateManagerFactory.create(appContext.applicationContext).also { manager ->
                    manager.registerListener(installStateListener)
                    listenerRegistered = true
                    appUpdateManager = manager
                }
            }.getOrNull()
        }
    }

    fun checkForUpdate(language: AppLanguage, silent: Boolean = false) {
        val manager = getOrCreateManager()
        if (manager == null) {
            if (!silent) {
                _state.update {
                    it.copy(
                        status = PlayInAppUpdateStatus.UNAVAILABLE,
                        statusMessage = tr(
                            language,
                            "سرویس آپدیت گوگل‌پلی روی این دستگاه در دسترس نیست.",
                            "Google Play update service is unavailable on this device.",
                        ),
                    )
                }
            }
            return
        }

        if (!silent) {
            _state.update {
                it.copy(status = PlayInAppUpdateStatus.CHECKING, statusMessage = null)
            }
        }

        manager.appUpdateInfo
            .addOnSuccessListener { info ->
                handleAppUpdateInfo(info = info, language = language)
            }
            .addOnFailureListener { err ->
                val errorCode = (err as? InstallException)?.errorCode
                val isNotPlayOwned = errorCode == InstallErrorCode.ERROR_APP_NOT_OWNED ||
                    errorCode == InstallErrorCode.ERROR_PLAY_STORE_NOT_FOUND ||
                    errorCode == InstallErrorCode.ERROR_API_NOT_AVAILABLE ||
                    errorCode == InstallErrorCode.ERROR_INSTALL_NOT_ALLOWED

                if (silent && isNotPlayOwned) {
                    // Keep silent on sideloaded / debug / emulator builds without Play Store ownership
                    if (_state.value.status == PlayInAppUpdateStatus.IDLE) {
                        _state.update { it.copy(status = PlayInAppUpdateStatus.UNAVAILABLE, statusMessage = null) }
                    }
                    return@addOnFailureListener
                }

                _state.update {
                    it.copy(
                        status = if (isNotPlayOwned) PlayInAppUpdateStatus.UNAVAILABLE else PlayInAppUpdateStatus.FAILED,
                        statusMessage = if (isNotPlayOwned) {
                            tr(
                                language,
                                "آپدیت تفاضلی خودکار برای نصب‌های مستقیم از گوگل‌پلی فعال است. از لینک صفحه گوگل‌پلی زیر استفاده کنید.",
                                "In-app delta updates activate for Google Play installs. Use the Google Play store button above to check or update.",
                            )
                        } else {
                            err.localizedMessage ?: tr(
                                language,
                                "بررسی آپدیت گوگل‌پلی ناموفق بود.",
                                "Failed to check Google Play updates.",
                            )
                        },
                    )
                }
            }
    }

    private fun handleAppUpdateInfo(info: AppUpdateInfo, language: AppLanguage) {
        if (info.installStatus() == InstallStatus.DOWNLOADED) {
            latestAppUpdateInfo = info
            _state.update {
                it.copy(
                    status = PlayInAppUpdateStatus.DOWNLOADED,
                    availableVersionCode = info.availableVersionCode(),
                    totalBytesToDownload = info.totalBytesToDownload().coerceAtLeast(it.totalBytesToDownload),
                    bytesDownloaded = info.totalBytesToDownload().coerceAtLeast(it.bytesDownloaded),
                    isFlexibleAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
                    isImmediateAllowed = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
                    clientVersionStalenessDays = info.clientVersionStalenessDays(),
                    updatePriority = info.updatePriority(),
                    statusMessage = tr(
                        language,
                        "پچ کم‌حجم نسخه جدید دانلود شده و آماده نصب است.",
                        "Compact update patch downloaded and ready to install.",
                    ),
                )
            }
            return
        }

        val availability = info.updateAvailability()
        when (availability) {
            UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                latestAppUpdateInfo = info
                _state.update {
                    it.copy(
                        status = PlayInAppUpdateStatus.DOWNLOADING,
                        availableVersionCode = info.availableVersionCode(),
                        bytesDownloaded = info.bytesDownloaded(),
                        totalBytesToDownload = info.totalBytesToDownload(),
                        isFlexibleAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
                        isImmediateAllowed = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
                        clientVersionStalenessDays = info.clientVersionStalenessDays(),
                        updatePriority = info.updatePriority(),
                        statusMessage = null,
                    )
                }
            }
            UpdateAvailability.UPDATE_AVAILABLE -> {
                latestAppUpdateInfo = info
                _state.update {
                    it.copy(
                        status = PlayInAppUpdateStatus.AVAILABLE,
                        availableVersionCode = info.availableVersionCode(),
                        bytesDownloaded = 0L,
                        totalBytesToDownload = info.totalBytesToDownload(),
                        isFlexibleAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
                        isImmediateAllowed = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
                        clientVersionStalenessDays = info.clientVersionStalenessDays(),
                        updatePriority = info.updatePriority(),
                        statusMessage = null,
                    )
                }
            }
            UpdateAvailability.UPDATE_NOT_AVAILABLE -> {
                latestAppUpdateInfo = null
                _state.update {
                    it.copy(
                        status = PlayInAppUpdateStatus.UP_TO_DATE,
                        availableVersionCode = null,
                        bytesDownloaded = 0L,
                        totalBytesToDownload = 0L,
                        isFlexibleAllowed = false,
                        isImmediateAllowed = false,
                        statusMessage = null,
                    )
                }
            }
            else -> {
                _state.update {
                    it.copy(status = PlayInAppUpdateStatus.UNAVAILABLE, statusMessage = null)
                }
            }
        }
    }

    fun startDeltaUpdate(
        launcher: ActivityResultLauncher<IntentSenderRequest>,
        language: AppLanguage,
        preferImmediate: Boolean = false,
        onFallbackOpenPlayStore: () -> Unit = {},
    ) {
        val manager = getOrCreateManager()
        if (manager == null) {
            onFallbackOpenPlayStore()
            return
        }

        val cached = latestAppUpdateInfo
        if (cached == null) {
            // Re-fetch AppUpdateInfo before attempting to launch flow
            _state.update { it.copy(status = PlayInAppUpdateStatus.CHECKING, statusMessage = null) }
            manager.appUpdateInfo
                .addOnSuccessListener { fresh ->
                    handleAppUpdateInfo(fresh, language)
                    if (fresh.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE ||
                        fresh.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
                    ) {
                        launchWithInfo(manager, fresh, launcher, language, preferImmediate, onFallbackOpenPlayStore)
                    } else if (fresh.installStatus() == InstallStatus.DOWNLOADED) {
                        completeUpdate(language)
                    }
                }
                .addOnFailureListener {
                    onFallbackOpenPlayStore()
                }
            return
        }

        launchWithInfo(manager, cached, launcher, language, preferImmediate, onFallbackOpenPlayStore)
    }

    private fun launchWithInfo(
        manager: AppUpdateManager,
        info: AppUpdateInfo,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
        language: AppLanguage,
        preferImmediate: Boolean,
        onFallbackOpenPlayStore: () -> Unit,
    ) {
        val selectedType = choosePreferredUpdateType(
            isFlexibleAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
            isImmediateAllowed = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
            preferImmediate = preferImmediate,
            updatePriority = info.updatePriority(),
            stalenessDays = info.clientVersionStalenessDays(),
        )
        if (selectedType == null) {
            onFallbackOpenPlayStore()
            return
        }
        val options = AppUpdateOptions.newBuilder(selectedType)
            .setAllowAssetPackDeletion(true)
            .build()

        latestAppUpdateInfo = null // AppUpdateInfo is single-use per Play Core docs
        val started = runCatching {
            manager.startUpdateFlowForResult(info, launcher, options)
        }.getOrDefault(false)

        if (!started) {
            onFallbackOpenPlayStore()
        } else if (selectedType == AppUpdateType.FLEXIBLE) {
            _state.update {
                it.copy(
                    status = PlayInAppUpdateStatus.DOWNLOADING,
                    statusMessage = tr(
                        language,
                        "در حال دانلود پچ کم‌حجم از گوگل‌پلی...",
                        "Downloading compact Play delta patch...",
                    ),
                )
            }
        }
    }

    fun handleActivityResult(resultCode: Int, language: AppLanguage) {
        when (resultCode) {
            Activity.RESULT_OK -> Unit
            Activity.RESULT_CANCELED -> {
                _state.update {
                    it.copy(
                        status = if (it.availableVersionCode != null) {
                            PlayInAppUpdateStatus.AVAILABLE
                        } else {
                            PlayInAppUpdateStatus.IDLE
                        },
                        statusMessage = tr(
                            language,
                            "بروزرسانی لغو شد؛ هر زمان آماده بودید دوباره بزنید.",
                            "Update postponed; tap anytime to download the delta patch.",
                        ),
                    )
                }
            }
            else -> {
                _state.update {
                    it.copy(
                        status = PlayInAppUpdateStatus.FAILED,
                        statusMessage = tr(
                            language,
                            "شروع دانلود آپدیت گوگل‌پلی با خطا مواجه شد.",
                            "Failed to launch Google Play update flow.",
                        ),
                    )
                }
            }
        }
    }

    fun completeUpdate(language: AppLanguage) {
        val manager = getOrCreateManager() ?: return
        _state.update {
            it.copy(
                status = PlayInAppUpdateStatus.INSTALLING,
                statusMessage = tr(
                    language,
                    "در حال نصب نسخه جدید و راه‌اندازی مجدد...",
                    "Installing downloaded patch and restarting...",
                ),
            )
        }
        manager.completeUpdate()
            .addOnFailureListener { err ->
                _state.update {
                    it.copy(
                        status = PlayInAppUpdateStatus.DOWNLOADED,
                        statusMessage = err.localizedMessage ?: tr(
                            language,
                            "تکمیل نصب آپدیت ناموفق بود؛ دوباره امتحان کنید.",
                            "Could not finish update installation; try again.",
                        ),
                    )
                }
            }
    }

    fun close() {
        val manager = appUpdateManager ?: return
        if (listenerRegistered) {
            runCatching { manager.unregisterListener(installStateListener) }
            listenerRegistered = false
        }
    }

    companion object {
        fun formatBytesAsMb(
            bytes: Long,
            language: AppLanguage,
            includeUnit: Boolean = true,
        ): String {
            val mb = (bytes.coerceAtLeast(0L).toDouble() / (1024.0 * 1024.0))
            val rawNum = String.format(Locale.US, "%.1f", mb)
            val localizedNum = if (language.isPersian) {
                formatDigits(rawNum.replace('.', '٫'), language)
            } else {
                rawNum
            }
            if (!includeUnit) return localizedNum
            return if (language.isPersian) "$localizedNum مگابایت" else "$localizedNum MB"
        }

        fun shouldPreferImmediateUpdate(
            updatePriority: Int,
            stalenessDays: Int?,
            isFlexibleAllowed: Boolean,
            isImmediateAllowed: Boolean,
        ): Boolean {
            if (!isImmediateAllowed) return false
            if (!isFlexibleAllowed) return true
            return updatePriority >= 4 || (stalenessDays != null && stalenessDays >= 7)
        }

        fun choosePreferredUpdateType(
            isFlexibleAllowed: Boolean,
            isImmediateAllowed: Boolean,
            preferImmediate: Boolean,
            updatePriority: Int,
            stalenessDays: Int?,
        ): Int? {
            if (preferImmediate && isImmediateAllowed) return AppUpdateType.IMMEDIATE
            if (shouldPreferImmediateUpdate(updatePriority, stalenessDays, isFlexibleAllowed, isImmediateAllowed)) {
                return AppUpdateType.IMMEDIATE
            }
            if (isFlexibleAllowed) return AppUpdateType.FLEXIBLE
            if (isImmediateAllowed) return AppUpdateType.IMMEDIATE
            return null
        }
    }
}
