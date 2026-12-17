package com.example.dailyplanner

import android.app.Activity
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

/**
 * Firebase sign-in helpers. Google uses Credential Manager; phone sign-in uses Firebase SMS OTP.
 * The Firebase Android app must be registered and app/google-services.json must be present.
 */
class FirebaseAuthController(
    private val activity: Activity,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private var verificationId: String? = null
    private val credentialManager = CredentialManager.create(activity)

    fun signInWithGoogle(onComplete: (Result<Unit>) -> Unit) {
        val resourceId = activity.resources.getIdentifier(
            "default_web_client_id", "string", activity.packageName
        )
        if (resourceId == 0) {
            onComplete(Result.failure(IllegalStateException(
                "Firebase Google client configuration is missing. Add the real google-services.json file."
            )))
            return
        }

        val option = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(activity.getString(resourceId))
            .setAutoSelectEnabled(false)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()

        credentialManager.getCredentialAsync(
            activity,
            request,
            null,
            ContextCompat.getMainExecutor(activity),
            object : androidx.credentials.CredentialManagerCallback<
                androidx.credentials.GetCredentialResponse,
                GetCredentialException
            > {
                override fun onResult(result: androidx.credentials.GetCredentialResponse) {
                    try {
                        val credential = result.credential
                        if (credential !is CustomCredential ||
                            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                        ) {
                            onComplete(Result.failure(IllegalStateException("Google sign-in returned an unsupported credential.")))
                            return
                        }
                        val google = GoogleIdTokenCredential.createFrom(credential.data)
                        val firebaseCredential = GoogleAuthProvider.getCredential(google.idToken, null)
                        auth.signInWithCredential(firebaseCredential).addOnCompleteListener(activity) { task ->
                            if (task.isSuccessful) onComplete(Result.success(Unit))
                            else onComplete(Result.failure(task.exception ?: IllegalStateException("Google sign-in failed.")))
                        }
                    } catch (error: Exception) {
                        onComplete(Result.failure(error))
                    }
                }

                override fun onError(error: GetCredentialException) {
                    onComplete(Result.failure(error))
                }
            }
        )
    }

    fun sendPhoneCode(phoneNumberE164: String, onCodeSent: () -> Unit, onComplete: (Result<Unit>) -> Unit) {
        val normalized = phoneNumberE164.trim()
        if (!normalized.matches(Regex("^\\+[1-9]\\d{7,14}$"))) {
            onComplete(Result.failure(IllegalArgumentException("Enter a valid phone number with country code, e.g. +919876543210.")))
            return
        }

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: com.google.firebase.auth.PhoneAuthCredential) {
                auth.signInWithCredential(credential).addOnCompleteListener(activity) { task ->
                    if (task.isSuccessful) onComplete(Result.success(Unit))
                    else onComplete(Result.failure(task.exception ?: IllegalStateException("Phone sign-in failed.")))
                }
            }

            override fun onVerificationFailed(error: com.google.firebase.FirebaseException) {
                onComplete(Result.failure(error))
            }

            override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                verificationId = id
                onCodeSent()
            }
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(normalized)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun verifyPhoneCode(code: String, onComplete: (Result<Unit>) -> Unit) {
        val id = verificationId
        if (id.isNullOrBlank()) {
            onComplete(Result.failure(IllegalStateException("Request a verification code first.")))
            return
        }
        if (!code.trim().matches(Regex("^\\d{6}$"))) {
            onComplete(Result.failure(IllegalArgumentException("Enter the 6-digit verification code.")))
            return
        }
        val credential = PhoneAuthProvider.getCredential(id, code.trim())
        auth.signInWithCredential(credential).addOnCompleteListener(activity) { task ->
            if (task.isSuccessful) onComplete(Result.success(Unit))
            else onComplete(Result.failure(task.exception ?: IllegalStateException("Phone verification failed.")))
        }
    }
}
