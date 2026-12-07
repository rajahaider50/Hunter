package com.example.data.remote

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.core.i18n.BilingualText
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface GoogleSignInOutcome {
    data class Success(val user: FirebaseUser) : GoogleSignInOutcome
    data object Cancelled : GoogleSignInOutcome
    data class Failure(val message: BilingualText) : GoogleSignInOutcome
}

/**
 * Google Sign-In client backed by Jetpack Credential Manager + Firebase Auth.
 * Anonymous authentication is strictly prohibited and never invoked.
 */
class GoogleCredentialAuthClient(
    private val context: Context,
    private val firebaseAuth: FirebaseAuth = FirebaseProvider.auth(),
) {
    private val credentialManager = CredentialManager.create(context)

    suspend fun signInWithGoogle(activityContext: Context): GoogleSignInOutcome {
        val activity = activityContext.findActivity()
            ?: return GoogleSignInOutcome.Failure(
                BilingualText(
                    en = "Unable to launch Google Sign-In outside an active screen context.",
                    ur = "گوگل سائن ان کھولنے کے لیے فعال اسکرین درکار ہے۔",
                ),
            )

        val webClientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull().orEmpty()
        if (webClientId.isBlank()) {
            return GoogleSignInOutcome.Failure(
                BilingualText(
                    en = "Firebase OAuth client configuration is missing.",
                    ur = "فائر بیس او آتھ کلائنٹ کنفیگریشن موجود نہیں ہے۔",
                ),
            )
        }

        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = try {
                credentialManager.getCredential(activity, request)
            } catch (_: NoCredentialException) {
                val fallbackOption = GetSignInWithGoogleOption.Builder(webClientId).build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                credentialManager.getCredential(activity, fallbackRequest)
            }

            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleToken.idToken, null)
                val authResult = firebaseAuth.signInWithCredential(firebaseCred).await()
                val user = authResult.user
                if (user != null) {
                    GoogleSignInOutcome.Success(user)
                } else {
                    GoogleSignInOutcome.Failure(
                        BilingualText(
                            en = "Sign-in did not return an authenticated user.",
                            ur = "سائن ان مکمل نہیں ہو سکا۔",
                        ),
                    )
                }
            } else {
                GoogleSignInOutcome.Failure(
                    BilingualText(
                        en = "Unsupported credential type returned.",
                        ur = "غیر متوقع اسناد موصول ہوئیں۔",
                    ),
                )
            }
        } catch (_: GetCredentialCancellationException) {
            GoogleSignInOutcome.Cancelled
        } catch (e: GetCredentialException) {
            GoogleSignInOutcome.Failure(
                BilingualText(
                    en = "Google Sign-In unavailable on this device/emulator (${e.errorMessage ?: e.type}). Verify a Google account is signed in on the device.",
                    ur = "اس ڈیوائس پر گوگل سائن ان دستیاب نہیں (${e.type})۔ یقینی بنائیں کہ ڈیوائس پر گوگل اکاؤنٹ لاگ ان ہے۔",
                ),
            )
        } catch (e: Exception) {
            GoogleSignInOutcome.Failure(
                BilingualText(
                    en = "Authentication failed: ${e.localizedMessage ?: "Unknown error"}",
                    ur = "تصدیق ناکام رہی۔ دوبارہ کوشش کریں۔",
                ),
            )
        }
    }

    suspend fun signOutSafely() {
        withContext(NonCancellable) {
            runCatching { credentialManager.clearCredentialState(ClearCredentialStateRequest()) }
            firebaseAuth.signOut()
        }
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
