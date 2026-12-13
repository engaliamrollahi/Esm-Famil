package com.example.ui.components

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LocalAccountAuthManager
import com.example.data.LocalAccountUiState
import com.example.data.OtpDeliveryChannel
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.PlayerAvatar
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatNum
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.ScoreTenGreen
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileAuthAndGoogleCard(
    stats: AppStats,
    localAuthState: LocalAccountUiState,
    onLoginLocal: (username: String, password: String) -> Unit,
    onRegisterLocal: (username: String, password: String, email: String, mobile: String, twoFactorEnabled: Boolean) -> Unit,
    onSelectTwoFactorChannel: (OtpDeliveryChannel) -> Unit,
    onVerifyTwoFactorCode: (String) -> Unit,
    onResendTwoFactorCode: () -> Unit,
    onCancelTwoFactor: () -> Unit,
    onToggleTwoFactor: (Boolean) -> Unit,
    onSignOutLocal: () -> Unit,
    onClearLocalAuthMessages: () -> Unit,
    onGoogleSignIn: (Context, Boolean) -> Unit,
    onApplyGoogleProfile: () -> Unit,
    onGoogleSignOut: () -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onClearCustomPhoto: () -> Unit,
    onUpdateProfileAvatarOnly: (String, PlayerAvatar, Boolean) -> Unit,
    isGoogleAuthenticating: Boolean,
    googleAuthError: String?,
    onClearGoogleError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = currentAppLanguage()
    val context = LocalContext.current
    val hasActivePhoto = stats.customPhotoBase64.isNotBlank() || stats.googlePhotoUrl.isNotBlank()

    var isSignUpTab by remember { mutableStateOf(false) }
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var mobileInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var enableTwoFactorOnSignUp by remember { mutableStateOf(true) }
    var otpCodeInput by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onPickPhoto(uri)
    }

    val pendingChallenge = localAuthState.pendingTwoFactor
    var remainingOtpSeconds by remember(pendingChallenge?.issuedCode, pendingChallenge?.expiresAtMs) {
        mutableIntStateOf(
            if (pendingChallenge == null) 0
            else ((pendingChallenge.expiresAtMs - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0),
        )
    }
    LaunchedEffect(pendingChallenge?.issuedCode, pendingChallenge?.expiresAtMs) {
        otpCodeInput = ""
        if (pendingChallenge != null) {
            while (true) {
                val rem = ((pendingChallenge.expiresAtMs - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
                remainingOtpSeconds = rem
                if (rem <= 0) break
                delay(1_000L)
            }
        }
    }

    val visibleLapis = cardSurfaceAccent(LapisBlue)
    val visibleTeal = cardSurfaceAccent(PersianTeal)
    Game3DSurfaceCard(
        cornerRadius = 22.dp,
        borderColor = visibleLapis.copy(alpha = 0.65f),
        contentPadding = 14.dp,
        infoTitle = tr(lang, "راهنمای حساب کاربری، ۲FA و ورود گوگل", "Account, 2FA & Google Sign-In Guide"),
        infoBody = tr(
            lang,
            "می‌توانید حساب محلی با رمز عبور و تایید دو مرحله‌ای ۶ رقمی (پیامک یا ایمیل) بسازید، یا با یک لمس به حساب گوگل خود متصل شوید تا در اتاق‌های آنلاین و عکس پروفایل از آن استفاده کنید.",
            "Register or sign in locally with optional 6-digit OTP Two-Factor Authentication, or connect your Google account for Cloud Online rooms and profile photo syncing.",
        ),
        infoHighlights = listOf(
            tr(lang, "بدون نیاز به رمز یا تایید پیچیده در بازی آفلاین", "Offline play works smoothly with zero login"),
            tr(lang, "اطلاعات اختیاری سن و جنسیت تاثیری روی بازی ندارد", "Optional age & gender only personalize greetings"),
        ),
        infoTestTag = "profile_auth_info_btn",
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_auth_and_google_card"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Card Header: Username & Password + 2FA
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 22.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = visibleTeal.copy(alpha = 0.22f),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = visibleTeal,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = trTone(
                            lang,
                            "ورود و ثبت‌نام حساب کاربری (با تایید دو مرحله‌ای)",
                            "حساب کاربری و رمز عبور (با تایید دو مرحله‌ای 🔐)",
                            "Account Sign In & Sign Up (with 2FA)",
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = tr(
                            "ورود امن با نام کاربری و رمز عبور + کد ۶ رقمی ایمیل یا موبایل",
                            "Secure username/password login with 6-digit Email or Mobile OTP",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Local Auth Feedback Banners
            if (!localAuthState.authError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("local_auth_error_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Text(
                            text = localAuthState.authError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onClearLocalAuthMessages,
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = tr("بستن", "Close"),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            } else if (!localAuthState.infoMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ScoreTenGreen.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, ScoreTenGreen.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("local_auth_info_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = ScoreTenGreen,
                        )
                        Text(
                            text = localAuthState.infoMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = ScoreTenGreen,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onClearLocalAuthMessages,
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = tr("بستن", "Close"),
                                tint = ScoreTenGreen,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            // Branch 1: Active 2FA 6-digit OTP Verification Step
            if (pendingChallenge != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PersianTeal.copy(alpha = 0.08f),
                    border = BorderStroke(1.4.dp, PersianTeal.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("two_factor_challenge_box"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = PersianTeal,
                            )
                            Text(
                                text = tr(
                                    "تایید دو مرحله‌ای برای «${pendingChallenge.username}»",
                                    "2-Step Verification for \"${pendingChallenge.username}\"",
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = PersianTeal,
                            )
                        }

                        // User selects Email or Mobile for receiving the 6-digit OTP
                        Text(
                            text = tr(
                                "روش دریافت کد ۶ رقمی را انتخاب کنید:",
                                "Choose how to receive your 6-digit code:",
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            pendingChallenge.availableChannels.forEach { channel ->
                                val selected = pendingChallenge.selectedChannel == channel
                                val targetHint = when (channel) {
                                    OtpDeliveryChannel.EMAIL -> pendingChallenge.maskedEmail
                                    OtpDeliveryChannel.MOBILE -> pendingChallenge.maskedMobile
                                }
                                val title = when (lang) {
                                    AppLanguage.PERSIAN -> channel.titleFa
                                    AppLanguage.PERSIAN_SLANG -> channel.titleSlangFa
                                    AppLanguage.ENGLISH -> channel.titleEn
                                }
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectTwoFactorChannel(channel) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (channel == OtpDeliveryChannel.EMAIL) Icons.Rounded.Email else Icons.Rounded.Sms,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    label = {
                                        Text("$title ($targetHint)")
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PersianTeal.copy(alpha = 0.2f),
                                        selectedLabelColor = PersianTeal,
                                    ),
                                    modifier = Modifier.testTag("otp_channel_${channel.id}"),
                                )
                            }
                        }

                        // Delivered OTP Notification Banner (in-app dispatch preview, no SMS permission needed)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RoyalGold.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_preview_code_card"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = if (pendingChallenge.selectedChannel == OtpDeliveryChannel.EMAIL) {
                                            Icons.Rounded.MarkEmailRead
                                        } else {
                                            Icons.Rounded.Sms
                                        },
                                        contentDescription = null,
                                        tint = RoyalGold,
                                    )
                                    Column {
                                        Text(
                                            text = tr(
                                                "کد ۶ رقمی ارسال‌شده به ${pendingChallenge.codeSentToDisplay}:",
                                                "6-digit code sent to ${pendingChallenge.codeSentToDisplay}:",
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                        Text(
                                            text = pendingChallenge.issuedCode,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.testTag("otp_issued_code_text"),
                                        )
                                    }
                                }
                                TextButton(
                                    onClick = { otpCodeInput = pendingChallenge.issuedCode },
                                    modifier = Modifier.testTag("otp_autofill_button"),
                                ) {
                                    Text(tr("درج خودکار", "Auto-fill"), fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = otpCodeInput,
                            onValueChange = { raw ->
                                val digits = LocalAccountAuthManager.normalizeDigits(raw).filter { it.isDigit() }
                                if (digits.length <= 6) otpCodeInput = digits
                            },
                            label = { Text(tr("کد تایید ۶ رقمی", "6-Digit Verification Code")) },
                            placeholder = { Text("123456") },
                            leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            supportingText = {
                                Text(
                                    text = if (remainingOtpSeconds > 0) {
                                        tr("زمان باقی‌مانده: ${formatNum(remainingOtpSeconds)} ثانیه", "Expires in ${remainingOtpSeconds}s")
                                    } else {
                                        tr("اعتبار کد تمام شد؛ ارسال مجدد بزنید.", "Code expired; tap Resend.")
                                    },
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_code_input"),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { onVerifyTwoFactorCode(otpCodeInput) },
                                enabled = otpCodeInput.length == 6,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ScoreTenGreen),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp)
                                    .testTag("verify_otp_button"),
                            ) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("تایید و ورود", "Verify & Sign In"), fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onResendTwoFactorCode,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(48.dp)
                                    .testTag("resend_otp_button"),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(tr("کد جدید", "Resend"), style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        TextButton(
                            onClick = onCancelTwoFactor,
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("cancel_otp_button"),
                        ) {
                            Text(tr("انصراف و تغییر حساب", "Cancel & Change Account"))
                        }
                    }
                }
            }
            // Branch 2: Signed In with Username & Password
            else if (localAuthState.signedInAccount != null) {
                val account = localAuthState.signedInAccount
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ScoreTenGreen.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, ScoreTenGreen.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("local_account_signed_in_box"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("وارد شده با نام کاربری: ${account.username}", "Signed in as: ${account.username}"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ScoreTenGreen,
                                )
                                val channelsLabel = buildList {
                                    if (account.hasMobile) add("📱 ${account.mobile}")
                                    if (account.hasEmail) add("📧 ${account.email}")
                                }.joinToString("  •  ")
                                if (channelsLabel.isNotBlank()) {
                                    Text(
                                        text = channelsLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onSignOutLocal,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("local_account_signout_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(tr("خروج", "Sign Out"), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("تایید دو مرحله‌ای (کد ۶ رقمی)", "Two-Factor Auth (6-digit OTP)"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = tr(
                                        "هنگام ورود بعدی از طریق ایمیل یا موبایل کد ۶ رقمی بفرست",
                                        "Send a 6-digit code via Email or Mobile on next sign in",
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = account.twoFactorEnabled,
                                onCheckedChange = onToggleTwoFactor,
                                modifier = Modifier.testTag("local_account_2fa_switch"),
                            )
                        }
                    }
                }
            }
            // Branch 3: Sign In / Sign Up Tabs
            else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = !isSignUpTab,
                        onClick = {
                            isSignUpTab = false
                            onClearLocalAuthMessages()
                        },
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = {
                            Text(tr("ورود", "Sign In"), fontWeight = FontWeight.Bold)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("auth_tab_signin"),
                    )
                    FilterChip(
                        selected = isSignUpTab,
                        onClick = {
                            isSignUpTab = true
                            onClearLocalAuthMessages()
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = {
                            Text(tr("ثبت نام", "Sign Up"), fontWeight = FontWeight.Bold)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("auth_tab_signup"),
                    )
                }

                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = { usernameInput = it },
                    label = { Text(tr("نام کاربری", "Username")) },
                    placeholder = { Text(tr("مثلاً: ali_king14", "e.g. ali_king14")) },
                    leadingIcon = { Icon(Icons.Rounded.AccountCircle, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_username_input"),
                )

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text(tr("رمز عبور", "Password")) },
                    placeholder = { Text(tr("حداقل ۶ کاراکتر", "At least 6 characters")) },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = tr("نمایش رمز", "Toggle password"),
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_password_input"),
                )

                if (isSignUpTab) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = RoyalGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = trTone(
                                lang,
                                "برای ثبت‌نام شماره موبایل یا ایمیل را وارد کنید (حداقل یکی الزامیه).",
                                "شماره موبایل یا ایمیلتو بنویس؛ حداقل یکی الزامیه که کد ۲ مرحله‌ای بیاد برات!",
                                "Enter Mobile Number or Email (at least one is required).",
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }

                    OutlinedTextField(
                        value = mobileInput,
                        onValueChange = { mobileInput = it },
                        label = { Text(tr("شماره موبایل ایران (+98) — اختیاری اگر ایمیل دارید", "Iran Mobile (+98) — optional if email filled")) },
                        placeholder = { Text("+98 912 345 6789") },
                        supportingText = {
                            Text(
                                text = tr(
                                    "پیش‌شماره +98 خودکار اعمال می‌شود؛ کد تایید دو مرحله‌ای درون برنامه/پیامک شبیه‌سازی‌شده یا ایمیل ارسال می‌شود.",
                                    "+98 prefix auto-applied; 2FA code is delivered via in-app +98 SMS preview or Email.",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_mobile_input"),
                    )

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text(tr("ایمیل (اختیاری اگر موبایل دارید)", "Email (optional if mobile filled)")) },
                        placeholder = { Text("name@example.com") },
                        leadingIcon = { Icon(Icons.Rounded.AlternateEmail, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = tr("فعال‌سازی تایید دو مرحله‌ای (کد ۶ رقمی)", "Enable 2-Step Verification (6-digit OTP)"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = enableTwoFactorOnSignUp,
                            onCheckedChange = { enableTwoFactorOnSignUp = it },
                            modifier = Modifier.testTag("auth_signup_2fa_switch"),
                        )
                    }

                    Button(
                        onClick = {
                            onRegisterLocal(
                                usernameInput,
                                passwordInput,
                                emailInput,
                                mobileInput,
                                enableTwoFactorOnSignUp,
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PersianTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("auth_signup_submit_button"),
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr("ثبت‌نام و ساخت حساب", "Create Account"), fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = { onLoginLocal(usernameInput, passwordInput) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PersianTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("auth_signin_submit_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr("ورود با نام کاربری", "Sign In with Username"), fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Divider before Google Sign-In at the bottom of the Auth Card
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text(
                    text = tr("یا ورود سریع با گوگل", "OR QUICK SIGN IN WITH GOOGLE"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                )
                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            if (!googleAuthError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_google_error_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Text(
                            text = googleAuthError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onClearGoogleError,
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = tr("بستن خطا", "Dismiss error"),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            // Google Sign-In Section (at bottom of Auth card)
            if (!stats.isGoogleSignedIn) {
                Button(
                    onClick = { onGoogleSignIn(context, true) },
                    enabled = !isGoogleAuthenticating,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LapisBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("profile_google_signin_button"),
                ) {
                    if (isGoogleAuthenticating) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isGoogleAuthenticating) {
                            tr("در حال اتصال به گوگل...", "Connecting to Google...")
                        } else {
                            tr("ورود با گوگل (دریافت خودکار نام، ایمیل و عکس)", "Sign in with Google")
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = LapisBlue.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, LapisBlue.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PlayerAvatarBadge(
                                avatar = stats.avatar,
                                size = 40.dp,
                                photoBase64 = "",
                                photoUrl = stats.googlePhotoUrl,
                                gameCharacterId = stats.selectedGameCharacterId,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("حساب گوگل متصل است", "Google Account Connected"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ScoreTenGreen,
                                )
                                Text(
                                    text = stats.googleEmail.ifBlank { stats.playerName },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = onApplyGoogleProfile,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("profile_apply_google_button"),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tr("بروزرسانی اسم و عکس گوگل", "Use Google Name & Photo"),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            OutlinedButton(
                                onClick = onGoogleSignOut,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(0.8f)
                                    .testTag("profile_google_signout_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(tr("خروج", "Sign Out"), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // Personal Photo Upload Row (Zero-Permission Photo Picker)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PersianTeal),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("profile_upload_photo_button"),
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("آپلود عکس شخصی", "Upload Personal Photo"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (hasActivePhoto) {
                    OutlinedButton(
                        onClick = {
                            onClearCustomPhoto()
                            onUpdateProfileAvatarOnly(stats.playerName, stats.avatar, true)
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(48.dp)
                            .testTag("profile_remove_photo_button"),
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = tr("استفاده از آواتار", "Use Avatar"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}
