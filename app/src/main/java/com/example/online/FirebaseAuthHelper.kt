package com.example.online

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class GoogleAuthProfile(
    val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String,
)

sealed class GoogleSignInOutcome {
    data class Success(val profile: GoogleAuthProfile) : GoogleSignInOutcome()
    data object Cancelled : GoogleSignInOutcome()
    data class Error(val message: String) : GoogleSignInOutcome()
}

class FirebaseAuthHelper(private val appContext: Context) {

    fun currentSignedInProfile(): GoogleAuthProfile? {
        val user = Firebase.auth.currentUser ?: return null
        return user.toGoogleAuthProfile()
    }

    suspend fun signInWithGoogle(activityContext: Context): GoogleSignInOutcome {
        return try {
            val serverClientId = appContext.getString(R.string.default_web_client_id)
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()

            val credentialManager = CredentialManager.create(activityContext)
            val result = credentialManager.getCredential(
                request = request,
                context = activityContext,
            )

            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                val authResult = Firebase.auth.signInWithCredential(firebaseCred).await()
                val user = authResult.user
                    ?: return GoogleSignInOutcome.Error("ورود انجام شد اما اطلاعات کاربر دریافت نشد.")
                val profile = GoogleAuthProfile(
                    uid = user.uid,
                    displayName = user.displayName?.takeIf { it.isNotBlank() }
                        ?: googleIdTokenCredential.displayName.orEmpty(),
                    email = user.email?.takeIf { it.isNotBlank() } ?: googleIdTokenCredential.id,
                    photoUrl = user.photoUrl?.toString()?.takeIf { it.isNotBlank() }
                        ?: googleIdTokenCredential.profilePictureUri?.toString().orEmpty(),
                )
                GoogleSignInOutcome.Success(profile)
            } else {
                GoogleSignInOutcome.Error("نوع اعتبار گوگل معتبر نیست.")
            }
        } catch (_: GetCredentialCancellationException) {
            GoogleSignInOutcome.Cancelled
        } catch (_: NoCredentialException) {
            GoogleSignInOutcome.Error("هیچ حساب گوگلی روی این دستگاه یافت نشد. لطفاً ابتدا حساب گوگل اضافه کنید.")
        } catch (e: Exception) {
            Log.e("FirebaseAuthHelper", "Google sign-in failed", e)
            GoogleSignInOutcome.Error(
                "ورود با گوگل ناموفق بود: ${e.localizedMessage ?: "خطای احراز هویت"}"
            )
        }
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
        return GoogleAuthProfile(
            uid = uid,
            displayName = displayName.orEmpty(),
            email = email.orEmpty(),
            photoUrl = photoUrl?.toString().orEmpty(),
        )
    }
}
