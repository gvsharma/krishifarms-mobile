package com.krishifarms.mobile.feature.auth.domain.repository

import com.krishifarms.mobile.core.common.Result
import com.krishifarms.mobile.feature.auth.data.firebase.PhoneVerificationResult
import com.krishifarms.mobile.feature.auth.domain.model.User
import com.krishifarms.mobile.feature.auth.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>
    val observeSession: Flow<UserSession?>
    val isLoggedIn: Flow<Boolean>

    suspend fun login(mobile: String, password: String, rememberLogin: Boolean): Result<UserSession>
    suspend fun sendPhoneOtp(activity: android.app.Activity, mobile: String): Result<PhoneVerificationResult>
    suspend fun completeFirebaseOtpLogin(
        verificationId: String,
        otp: String,
        rememberLogin: Boolean,
    ): Result<UserSession>
    suspend fun exchangeFirebaseLogin(
        firebaseIdToken: String,
        rememberLogin: Boolean,
    ): Result<UserSession>
    suspend fun refreshToken(): Result<Unit>
    suspend fun logout(): Result<Unit>
    suspend fun restoreSession(): Result<UserSession?>
    suspend fun refreshProfile(): Result<Unit>
}
