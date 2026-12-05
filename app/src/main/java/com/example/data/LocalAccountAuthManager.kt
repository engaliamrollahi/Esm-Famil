package com.example.data

import com.example.model.AppLanguage
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom

enum class OtpDeliveryChannel(
    val id: String,
    val titleFa: String,
    val titleSlangFa: String,
    val titleEn: String,
) {
    EMAIL("email", "ایمیل", "ایمیل 📧", "Email"),
    MOBILE("mobile", "شماره موبایل", "پیامک موبایل 📱", "Mobile SMS");

    companion object {
        fun fromId(raw: String?): OtpDeliveryChannel {
            return entries.find { it.id == raw || it.name == raw } ?: EMAIL
        }
    }
}

data class LocalAccountRecord(
    val username: String,
    val saltHex: String,
    val passwordHashHex: String,
    val email: String = "",
    val mobile: String = "",
    val twoFactorEnabled: Boolean = true,
    val preferredOtpChannel: OtpDeliveryChannel = OtpDeliveryChannel.EMAIL,
    val createdAtMs: Long = 0L,
) {
    val normalizedUsername: String get() = username.trim().lowercase()
    val hasEmail: Boolean get() = email.isNotBlank()
    val hasMobile: Boolean get() = mobile.isNotBlank()

    fun availableChannels(): List<OtpDeliveryChannel> = buildList {
        if (hasEmail) add(OtpDeliveryChannel.EMAIL)
        if (hasMobile) add(OtpDeliveryChannel.MOBILE)
    }
}

data class PendingTwoFactorChallenge(
    val username: String,
    val maskedEmail: String = "",
    val maskedMobile: String = "",
    val availableChannels: List<OtpDeliveryChannel>,
    val selectedChannel: OtpDeliveryChannel,
    val issuedCode: String,
    val expiresAtMs: Long,
    val attemptsRemaining: Int = 5,
    val codeSentToDisplay: String = "",
)

data class LocalAccountUiState(
    val signedInAccount: LocalAccountRecord? = null,
    val pendingTwoFactor: PendingTwoFactorChallenge? = null,
    val registeredAccountsCount: Int = 0,
    val authError: String? = null,
    val infoMessage: String? = null,
) {
    val isSignedIn: Boolean get() = signedInAccount != null
}

sealed interface RegistrationValidationResult {
    data class Valid(
        val cleanUsername: String,
        val cleanEmail: String,
        val cleanMobile: String,
        val preferredChannel: OtpDeliveryChannel,
    ) : RegistrationValidationResult

    data class Invalid(val messageFa: String, val messageSlangFa: String, val messageEn: String) : RegistrationValidationResult
}

object LocalAccountAuthManager {

    private val secureRandom = SecureRandom()
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val USERNAME_REGEX = Regex("^[A-Za-z0-9_.-]{3,24}$")
    const val OTP_TTL_MS = 120_000L

    fun normalizeDigits(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun normalizeMobile(raw: String): String {
        val latin = normalizeDigits(raw).trim()
        if (latin.isBlank()) return ""
        val hasPlus = latin.startsWith("+")
        val digitsOnly = latin.filter { it.isDigit() }
        if (digitsOnly.isEmpty()) return ""
        return when {
            digitsOnly.startsWith("0098") && digitsOnly.length >= 13 -> {
                val national = digitsOnly.removePrefix("0098").trimStart('0')
                "+98$national"
            }
            digitsOnly.startsWith("980") && digitsOnly.length >= 13 -> {
                val national = digitsOnly.removePrefix("980").trimStart('0')
                "+98$national"
            }
            digitsOnly.startsWith("98") && digitsOnly.length in 12..13 -> {
                "+$digitsOnly"
            }
            digitsOnly.startsWith("09") && digitsOnly.length == 11 -> {
                "+98${digitsOnly.substring(1)}"
            }
            !hasPlus && digitsOnly.startsWith("9") && digitsOnly.length == 10 -> {
                "+98$digitsOnly"
            }
            hasPlus -> "+$digitsOnly"
            else -> digitsOnly
        }
    }

    fun isValidEmail(email: String): Boolean {
        val clean = email.trim()
        return clean.length in 5..120 && EMAIL_REGEX.matches(clean)
    }

    fun isValidMobile(mobile: String): Boolean {
        val normalized = normalizeMobile(mobile)
        val digits = normalized.filter { it.isDigit() }
        if (normalized.startsWith("+98")) {
            return digits.length == 12 && digits.startsWith("989")
        }
        return digits.length in 10..15 && (digits.startsWith("09") || digits.startsWith("989") || normalized.startsWith("+"))
    }

    fun validateRegistration(
        usernameRaw: String,
        passwordRaw: String,
        emailRaw: String,
        mobileRaw: String,
        existingAccounts: List<LocalAccountRecord>,
    ): RegistrationValidationResult {
        val cleanUser = normalizeDigits(usernameRaw).trim()
        val cleanPass = passwordRaw
        val cleanEmail = emailRaw.trim().lowercase()
        val cleanMobile = normalizeMobile(mobileRaw)

        if (!USERNAME_REGEX.matches(cleanUser)) {
            return RegistrationValidationResult.Invalid(
                messageFa = "نام کاربری باید ۳ تا ۲۴ کاراکتر انگلیسی، عدد یا _ . - باشد.",
                messageSlangFa = "نام کاربریت باید ۳ تا ۲۴ تا حرف انگلیسی یا عدد و خط‌تیره باشه رفیق!",
                messageEn = "Username must be 3–24 characters (letters, digits, _, ., -).",
            )
        }
        if (existingAccounts.any { it.normalizedUsername == cleanUser.lowercase() }) {
            return RegistrationValidationResult.Invalid(
                messageFa = "این نام کاربری قبلاً ثبت شده است. لطفاً نام دیگری انتخاب کنید یا وارد شوید.",
                messageSlangFa = "این نام کاربری رو یکی دیگه قاپیده! یه اسم دیگه بزن یا برو بخش ورود.",
                messageEn = "This username is already taken. Choose another or Sign In.",
            )
        }
        if (cleanPass.length < 6) {
            return RegistrationValidationResult.Invalid(
                messageFa = "رمز عبور باید حداقل ۶ کاراکتر باشد.",
                messageSlangFa = "رمزت خیلی لاغره! حداقل ۶ تا کاراکتر بذار که هک نشی 🔐",
                messageEn = "Password must be at least 6 characters.",
            )
        }
        if (cleanEmail.isBlank() && cleanMobile.isBlank()) {
            return RegistrationValidationResult.Invalid(
                messageFa = "حداقل یکی از شماره موبایل یا ایمیل الزامی است.",
                messageSlangFa = "یا شماره موبایلتو بده یا ایمیلتو؛ حداقل یکیش واجبه که کد دو مرحله‌ای بیاد برات! 📱📧",
                messageEn = "At least one of mobile number or email is required.",
            )
        }
        if (cleanEmail.isNotBlank() && !isValidEmail(cleanEmail)) {
            return RegistrationValidationResult.Invalid(
                messageFa = "فرمت ایمیل وارد شده معتبر نیست (مثلاً user@example.com).",
                messageSlangFa = "این ایمیلی که زدی یه کم قاطی‌پاتیه! درستشو بنویس (مثل ali@gmail.com).",
                messageEn = "Please enter a valid email address.",
            )
        }
        if (cleanMobile.isNotBlank() && !isValidMobile(cleanMobile)) {
            return RegistrationValidationResult.Invalid(
                messageFa = "فرمت شماره موبایل معتبر نیست (مثلاً +989123456789 یا 09123456789).",
                messageSlangFa = "شماره موبایلت اشتباهه؛ با پیش‌شماره +98 مثل +989123456789 یا 09123456789 بزن!",
                messageEn = "Please enter a valid mobile number (e.g. +989123456789 or 09123456789).",
            )
        }
        val preferred = if (cleanMobile.isNotBlank()) OtpDeliveryChannel.MOBILE else OtpDeliveryChannel.EMAIL
        return RegistrationValidationResult.Valid(
            cleanUsername = cleanUser,
            cleanEmail = cleanEmail,
            cleanMobile = cleanMobile,
            preferredChannel = preferred,
        )
    }

    fun generateSaltHex(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hashPassword(password: String, saltHex: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$saltHex:$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verifyPassword(password: String, record: LocalAccountRecord): Boolean {
        return hashPassword(password, record.saltHex) == record.passwordHashHex
    }

    fun createAccountRecord(
        username: String,
        password: String,
        email: String,
        mobile: String,
        twoFactorEnabled: Boolean = true,
        nowMs: Long = System.currentTimeMillis(),
    ): LocalAccountRecord {
        val salt = generateSaltHex()
        val hash = hashPassword(password, salt)
        val cleanEmail = email.trim().lowercase()
        val cleanMobile = normalizeMobile(mobile)
        val preferred = if (cleanEmail.isNotBlank()) OtpDeliveryChannel.EMAIL else OtpDeliveryChannel.MOBILE
        return LocalAccountRecord(
            username = username.trim(),
            saltHex = salt,
            passwordHashHex = hash,
            email = cleanEmail,
            mobile = cleanMobile,
            twoFactorEnabled = twoFactorEnabled,
            preferredOtpChannel = preferred,
            createdAtMs = nowMs,
        )
    }

    fun generateSixDigitCode(): String {
        val value = 100_000 + secureRandom.nextInt(900_000)
        return value.toString()
    }

    fun maskEmail(email: String): String {
        val clean = email.trim()
        val at = clean.indexOf('@')
        if (at <= 1) return clean
        val local = clean.substring(0, at)
        val domain = clean.substring(at)
        val prefix = local.take(2)
        return "$prefix***$domain"
    }

    fun maskMobile(mobile: String): String {
        val clean = normalizeMobile(mobile)
        if (clean.length < 7) return clean
        return if (clean.startsWith("+98") && clean.length >= 10) {
            "+98 ${clean.substring(3, 6)}****${clean.takeLast(3)}"
        } else {
            "${clean.take(4)}****${clean.takeLast(3)}"
        }
    }

    fun createTwoFactorChallenge(
        account: LocalAccountRecord,
        preferredChannel: OtpDeliveryChannel = account.preferredOtpChannel,
        nowMs: Long = System.currentTimeMillis(),
    ): PendingTwoFactorChallenge {
        val available = account.availableChannels()
        val resolvedChannel = if (preferredChannel in available) {
            preferredChannel
        } else {
            available.firstOrNull() ?: OtpDeliveryChannel.EMAIL
        }
        val code = generateSixDigitCode()
        val maskedEmail = if (account.hasEmail) maskEmail(account.email) else ""
        val maskedMobile = if (account.hasMobile) maskMobile(account.mobile) else ""
        val targetDisplay = when (resolvedChannel) {
            OtpDeliveryChannel.EMAIL -> maskedEmail
            OtpDeliveryChannel.MOBILE -> maskedMobile
        }
        return PendingTwoFactorChallenge(
            username = account.username,
            maskedEmail = maskedEmail,
            maskedMobile = maskedMobile,
            availableChannels = available,
            selectedChannel = resolvedChannel,
            issuedCode = code,
            expiresAtMs = nowMs + OTP_TTL_MS,
            attemptsRemaining = 5,
            codeSentToDisplay = targetDisplay,
        )
    }

    private fun enc(v: String): String = URLEncoder.encode(v, "UTF-8")
    private fun dec(v: String): String = URLDecoder.decode(v, "UTF-8")

    fun encodeAccounts(records: List<LocalAccountRecord>): String {
        return records.joinToString(separator = "\n") { rec ->
            listOf(
                enc(rec.username),
                enc(rec.saltHex),
                enc(rec.passwordHashHex),
                enc(rec.email),
                enc(rec.mobile),
                if (rec.twoFactorEnabled) "1" else "0",
                enc(rec.preferredOtpChannel.id),
                rec.createdAtMs.toString(),
            ).joinToString(separator = "|")
        }
    }

    fun decodeAccounts(raw: String?): List<LocalAccountRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            raw.lineSequence()
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .mapNotNull { line ->
                    val parts = line.split('|')
                    if (parts.size < 8) return@mapNotNull null
                    val username = dec(parts[0]).trim()
                    val saltHex = dec(parts[1]).trim()
                    val passwordHashHex = dec(parts[2]).trim()
                    if (username.isBlank() || saltHex.isBlank() || passwordHashHex.isBlank()) return@mapNotNull null
                    LocalAccountRecord(
                        username = username,
                        saltHex = saltHex,
                        passwordHashHex = passwordHashHex,
                        email = dec(parts[3]).trim(),
                        mobile = dec(parts[4]).trim(),
                        twoFactorEnabled = parts[5] != "0",
                        preferredOtpChannel = OtpDeliveryChannel.fromId(dec(parts[6])),
                        createdAtMs = parts[7].toLongOrNull() ?: 0L,
                    )
                }
                .toList()
        }.getOrDefault(emptyList())
    }

    fun pickLocalized(language: AppLanguage, fa: String, slangFa: String, en: String): String {
        return when (language) {
            AppLanguage.PERSIAN -> fa
            AppLanguage.PERSIAN_SLANG -> slangFa
            AppLanguage.ENGLISH -> en
        }
    }
}
