package com.example.online

import android.content.Context
import android.util.Base64
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.model.PersianCalendarHelper
import com.example.model.PlayerGender
import com.google.android.gms.common.api.ApiException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class GoogleAuthProfile(
    val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String,
    val gender: PlayerGender = PlayerGender.UNSPECIFIED,
    val birthDateJalali: String = "",
    val ageYears: Int? = null,
)

sealed class GoogleSignInOutcome {
    data class Success(val profile: GoogleAuthProfile) : GoogleSignInOutcome()
    data object Cancelled : GoogleSignInOutcome()
    data class Error(val message: String) : GoogleSignInOutcome()
}

private data class JwtProfileClaims(
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val gender: PlayerGender = PlayerGender.UNSPECIFIED,
    val birthDateJalali: String = "",
    val ageYears: Int? = null,
)

class FirebaseAuthHelper(private val appContext: Context) {

    fun currentSignedInProfile(): GoogleAuthProfile? {
        val user = Firebase.auth.currentUser ?: return null
        return user.toGoogleAuthProfile()
    }

    suspend fun signInWithGoogle(activityContext: Context): GoogleSignInOutcome {
        return try {
            val serverClientId = appContext.getString(R.string.default_web_client_id).trim()
            if (serverClientId.isBlank()) {
                return GoogleSignInOutcome.Error("تنظیمات ورود با گوگل (Web Client ID) در پروژه ناقص است.")
            }

            val credentialManager = CredentialManager.create(activityContext)
            val result = requestGoogleCredential(
                credentialManager = credentialManager,
                activityContext = activityContext,
                serverClientId = serverClientId,
            )

            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val jwtClaims = parseIdTokenClaims(googleIdTokenCredential.idToken)
                val firebaseCred = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                val authResult = Firebase.auth.signInWithCredential(firebaseCred).await()
                val user = authResult.user
                    ?: Firebase.auth.currentUser
                    ?: return GoogleSignInOutcome.Error("ورود انجام شد اما اطلاعات کاربر دریافت نشد.")

                // Reload only if FirebaseUser didn't carry email/name directly yet
                if (user.email.isNullOrBlank() || user.displayName.isNullOrBlank()) {
                    runCatching { user.reload().await() }
                }

                val providerEmail = user.providerData
                    .firstNotNullOfOrNull { it.email?.takeIf(String::isNotBlank) }
                val providerName = user.providerData
                    .firstNotNullOfOrNull { it.displayName?.takeIf(String::isNotBlank) }
                val providerPhoto = user.providerData
                    .firstNotNullOfOrNull { it.photoUrl?.toString()?.takeIf(String::isNotBlank) }

                val credentialIdEmail = googleIdTokenCredential.id
                    .trim()
                    .takeIf { it.contains("@") }
                val resolvedEmail = listOfNotNull(
                    user.email?.trim()?.takeIf { it.isNotBlank() },
                    providerEmail?.trim(),
                    jwtClaims.email.takeIf { it.isNotBlank() },
                    credentialIdEmail,
                    googleIdTokenCredential.id.trim().takeIf { it.isNotBlank() },
                ).firstOrNull().orEmpty()

                val resolvedName = listOfNotNull(
                    user.displayName?.trim()?.takeIf { it.isNotBlank() },
                    providerName?.trim(),
                    googleIdTokenCredential.displayName?.trim()?.takeIf { it.isNotBlank() },
                    jwtClaims.displayName.takeIf { it.isNotBlank() },
                    resolvedEmail.substringBefore("@").takeIf { it.isNotBlank() },
                ).firstOrNull().orEmpty()

                val resolvedPhoto = listOfNotNull(
                    user.photoUrl?.toString()?.trim()?.takeIf { it.isNotBlank() },
                    providerPhoto?.trim(),
                    googleIdTokenCredential.profilePictureUri?.toString()?.trim()?.takeIf { it.isNotBlank() },
                    jwtClaims.photoUrl.takeIf { it.isNotBlank() },
                ).firstOrNull().orEmpty()

                val profile = GoogleAuthProfile(
                    uid = user.uid,
                    displayName = resolvedName,
                    email = resolvedEmail,
                    photoUrl = resolvedPhoto,
                    gender = jwtClaims.gender,
                    birthDateJalali = jwtClaims.birthDateJalali,
                    ageYears = jwtClaims.ageYears,
                )
                GoogleSignInOutcome.Success(profile)
            } else {
                GoogleSignInOutcome.Error("نوع اعتبار گوگل معتبر نیست (${credential.type}).")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            GoogleSignInOutcome.Cancelled
        } catch (_: NoCredentialException) {
            GoogleSignInOutcome.Error("هیچ حساب گوگلی روی این دستگاه یافت نشد. لطفاً ابتدا حساب گوگل اضافه کنید.")
        } catch (e: GetCredentialException) {
            Log.e("Auth", "Credential Manager Google sign-in failed (${e.type})", e)
            GoogleSignInOutcome.Error(
                "ورود با گوگل انجام نشد (${e.type}): ${e.localizedMessage ?: "خطای سرویس گوگل"}"
            )
        } catch (e: FirebaseAuthException) {
            Log.e("Auth", "Firebase signInWithCredential failed (${e.errorCode})", e)
            GoogleSignInOutcome.Error(
                "تأیید حساب گوگل در فایربیس ناموفق بود (${e.errorCode}): ${e.localizedMessage ?: "خطای احراز هویت"}"
            )
        } catch (e: Exception) {
            val apiCode = (e as? ApiException)?.statusCode
            Log.e("Auth", "Google sign-in failed (apiCode=$apiCode)", e)
            val codeSuffix = apiCode?.let { " (کد $it)" }.orEmpty()
            GoogleSignInOutcome.Error(
                "ورود با گوگل ناموفق بود$codeSuffix: ${e.localizedMessage ?: "خطای احراز هویت"}"
            )
        }
    }

    private suspend fun requestGoogleCredential(
        credentialManager: CredentialManager,
        activityContext: Context,
        serverClientId: String,
    ) = try {
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
        credentialManager.getCredential(
            request = request,
            context = activityContext,
        )
    } catch (e: Exception) {
        if (e is NoCredentialException || e is GetCredentialUnsupportedException) {
            Log.w("Auth", "Falling back to GetGoogleIdOption after ${e::class.simpleName}")
            val fallbackOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .setAutoSelectEnabled(false)
                .build()
            val fallbackRequest = GetCredentialRequest.Builder()
                .addCredentialOption(fallbackOption)
                .build()
            credentialManager.getCredential(
                request = fallbackRequest,
                context = activityContext,
            )
        } else {
            throw e
        }
    }

    private fun parseIdTokenClaims(idToken: String): JwtProfileClaims {
        return runCatching {
            val parts = idToken.split(".")
            if (parts.size < 2) return@runCatching JwtProfileClaims()
            val decodedBytes = Base64.decode(
                parts[1],
                Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING,
            )
            val json = JSONObject(String(decodedBytes, Charsets.UTF_8))
            val gender = PlayerGender.fromId(json.optString("gender", ""))
            val rawBirth = json.optString("birthdate", "").trim()
            val parsedGreg = PersianCalendarHelper.parseGregorianDate(rawBirth)
            val jalali = parsedGreg?.let { (y, m, d) ->
                PersianCalendarHelper.gregorianToJalali(y, m, d)
            }
            JwtProfileClaims(
                email = json.optString("email", "").trim(),
                displayName = json.optString("name", "").trim(),
                photoUrl = json.optString("picture", "").trim(),
                gender = gender,
                birthDateJalali = jalali?.toCanonicalString().orEmpty(),
                ageYears = jalali?.let { PersianCalendarHelper.calculateAgeYears(it) },
            )
        }.getOrDefault(JwtProfileClaims())
    }

    suspend fun signOut() {
        withContext(NonCancellable) {
            Firebase.auth.signOut()
            runCatching {
                CredentialManager.create(appContext)
                    .clearCredentialState(ClearCredentialStateRequest())
            }
        }
    }

    private fun FirebaseUser.toGoogleAuthProfile(): GoogleAuthProfile {
        val providerEmail = providerData.firstNotNullOfOrNull { it.email?.takeIf(String::isNotBlank) }
        val providerName = providerData.firstNotNullOfOrNull { it.displayName?.takeIf(String::isNotBlank) }
        val providerPhoto = providerData.firstNotNullOfOrNull { it.photoUrl?.toString()?.takeIf(String::isNotBlank) }
        return GoogleAuthProfile(
            uid = uid,
            displayName = displayName?.takeIf { it.isNotBlank() } ?: providerName.orEmpty(),
            email = email?.takeIf { it.isNotBlank() } ?: providerEmail.orEmpty(),
            photoUrl = photoUrl?.toString()?.takeIf { it.isNotBlank() } ?: providerPhoto.orEmpty(),
        )
    }
}
