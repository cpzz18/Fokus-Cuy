package com.example.fokus_cuy.feature.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.fokus_cuy.BuildConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.CancellationException

data class GoogleAccountProfile(
    val name: String,
    val email: String,
    val avatarUrl: String?
)

/**
 * Helper autentikasi Google Sign-In menggunakan Android Credential Manager.
 * Aman untuk offline/demo: jika GOOGLE_WEB_CLIENT_ID belum diisi di local.properties,
 * mengembalikan Result.failure dengan pesan instruksi yang jelas tanpa crash.
 */
object GoogleAuthHelper {

    private const val TAG = "GoogleAuthHelper"

    suspend fun signIn(context: Context): Result<GoogleAccountProfile> {
        val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
        if (webClientId.isEmpty()) {
            return Result.failure(
                IllegalStateException(
                    "GOOGLE_WEB_CLIENT_ID belum diisi di local.properties. Gunakan form manual atau isi Client ID terlebih dahulu."
                )
            )
        }

        val activityContext = context.findActivity() ?: context
        val credentialManager = CredentialManager.create(activityContext)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val result = credentialManager.getCredential(
                request = request,
                context = activityContext
            )
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val email = googleCred.id
                val displayName = googleCred.displayName?.takeIf { it.isNotBlank() }
                    ?: email.substringBefore("@").ifBlank { "Mahasiswa Fokus" }

                Result.success(
                    GoogleAccountProfile(
                        name = displayName,
                        email = email,
                        avatarUrl = googleCred.profilePictureUri?.toString()
                    )
                )
            } else {
                Result.failure(IllegalStateException("Tipe kredensial Google tidak dikenali."))
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google sign-in cancelled", e)
            Result.failure(IllegalStateException("Login Google dibatalkan."))
        } catch (e: NoCredentialException) {
            Log.e(TAG, "NoCredentialException: ${e.message}", e)
            val detail = e.errorMessage?.toString()?.takeIf { it.isNotBlank() } ?: e.message.orEmpty()
            Result.failure(
                IllegalStateException(
                    "Tidak ada akun Google tersedia / SHA-1 atau OAuth Consent belum aktif. Detail: $detail"
                )
            )
        } catch (e: GoogleIdTokenParsingException) {
            Log.e(TAG, "Token parsing failed", e)
            Result.failure(IllegalStateException("Gagal membaca token Google: ${e.message}"))
        } catch (e: GetCredentialException) {
            Log.e(TAG, "GetCredentialException: ${e.type} - ${e.errorMessage}", e)
            Result.failure(
                IllegalStateException("Gagal masuk dengan Google (${e.type}): ${e.errorMessage ?: e.message}")
            )
        }
    }

    suspend fun signOut(context: Context) {
        val activityContext = context.findActivity() ?: context
        try {
            CredentialManager.create(activityContext)
                .clearCredentialState(ClearCredentialStateRequest())
        } catch (e: CancellationException) {
            throw e
        } catch (e: ClearCredentialException) {
            Log.w(TAG, "Failed to clear CredentialManager state", e)
        } catch (e: Exception) {
            Log.w(TAG, "Unexpected error clearing CredentialManager state", e)
        }
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
