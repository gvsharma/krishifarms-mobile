package com.krishifarms.mobile.feature.auth.data.firebase

import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

sealed interface PhoneVerificationResult {
    data class CodeSent(val verificationId: String) : PhoneVerificationResult
    data class AutoVerified(val firebaseIdToken: String) : PhoneVerificationResult
}

/**
 * Firebase Phone Authentication — verifies phone ownership only.
 * CRM JWT is issued by the backend after obtaining a Firebase ID token.
 */
@Singleton
class FirebasePhoneAuthService @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
) {

    suspend fun sendVerificationCode(activity: Activity, e164Phone: String): PhoneVerificationResult =
        suspendCancellableCoroutine { continuation ->
            val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    firebaseAuth.signInWithCredential(credential)
                        .addOnCompleteListener { task ->
                            if (!continuation.isActive) return@addOnCompleteListener
                            if (!task.isSuccessful) {
                                continuation.resumeWithException(
                                    task.exception ?: IllegalStateException("Auto verification failed"),
                                )
                                return@addOnCompleteListener
                            }
                            fetchIdToken(
                                onSuccess = { token ->
                                    if (continuation.isActive) {
                                        continuation.resume(PhoneVerificationResult.AutoVerified(token))
                                    }
                                },
                                onFailure = { error ->
                                    if (continuation.isActive) {
                                        continuation.resumeWithException(error)
                                    }
                                },
                            )
                        }
                }

                override fun onVerificationFailed(exception: FirebaseException) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(exception)
                    }
                }

                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken,
                ) {
                    if (continuation.isActive) {
                        continuation.resume(PhoneVerificationResult.CodeSent(verificationId))
                    }
                }
            }

            val options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(e164Phone)
                .setTimeout(AUTH_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(callbacks)
                .build()

            PhoneAuthProvider.verifyPhoneNumber(options)
        }

    suspend fun signInAndGetIdToken(verificationId: String, otpCode: String): String =
        suspendCancellableCoroutine { continuation ->
            val credential = PhoneAuthProvider.getCredential(verificationId, otpCode)
            firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener { task ->
                    if (!continuation.isActive) return@addOnCompleteListener
                    if (!task.isSuccessful) {
                        continuation.resumeWithException(
                            task.exception ?: IllegalStateException("Firebase sign-in failed"),
                        )
                        return@addOnCompleteListener
                    }
                    fetchIdToken(
                        onSuccess = { token ->
                            if (continuation.isActive) continuation.resume(token)
                        },
                        onFailure = { error ->
                            if (continuation.isActive) continuation.resumeWithException(error)
                        },
                    )
                }
        }

    fun signOutFirebase() {
        firebaseAuth.signOut()
    }

    private fun fetchIdToken(onSuccess: (String) -> Unit, onFailure: (Throwable) -> Unit) {
        val user = firebaseAuth.currentUser
        if (user == null) {
            onFailure(IllegalStateException("Firebase user missing"))
            return
        }

        user.getIdToken(false)
            .addOnCompleteListener { tokenTask ->
                if (!tokenTask.isSuccessful) {
                    onFailure(
                        tokenTask.exception ?: IllegalStateException("Failed to fetch Firebase ID token"),
                    )
                    return@addOnCompleteListener
                }

                val token = tokenTask.result?.token
                if (token.isNullOrBlank()) {
                    onFailure(IllegalStateException("Firebase ID token was empty"))
                } else {
                    onSuccess(token)
                }
            }
    }

    private companion object {
        const val AUTH_TIMEOUT_SECONDS = 60L
    }
}

fun toE164IndianMobile(digits: String): String = "+91$digits"
