package com.krishifarms.mobile.feature.auth.data.repository

import com.krishifarms.mobile.core.common.Result
import com.krishifarms.mobile.core.locale.LocalePreferences
import com.krishifarms.mobile.core.network.NetworkResult
import com.krishifarms.mobile.core.network.safeApiCall
import com.krishifarms.mobile.core.security.session.SessionManager
import com.krishifarms.mobile.core.security.session.SessionSource
import com.krishifarms.mobile.feature.auth.data.dto.LoginRequest
import com.krishifarms.mobile.feature.auth.data.dto.RefreshTokenRequest
import com.krishifarms.mobile.feature.auth.data.firebase.FirebasePhoneAuthService
import com.krishifarms.mobile.feature.auth.data.firebase.PhoneVerificationResult
import com.krishifarms.mobile.feature.auth.data.firebase.toE164IndianMobile
import com.krishifarms.mobile.feature.auth.data.local.AuthPreferences
import com.krishifarms.mobile.feature.auth.data.local.TokenStorage
import com.krishifarms.mobile.feature.auth.data.mapper.SessionMapper
import com.krishifarms.mobile.feature.auth.data.remote.AuthApi
import com.krishifarms.mobile.feature.auth.domain.model.User
import com.krishifarms.mobile.feature.auth.domain.model.UserSession
import com.krishifarms.mobile.feature.auth.domain.repository.AuthRepository
import com.krishifarms.mobile.feature.devices.data.PushTokenRegistrar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage,
    private val authPreferences: AuthPreferences,
    private val sessionManager: SessionManager,
    private val sessionMapper: SessionMapper,
    private val firebasePhoneAuthService: FirebasePhoneAuthService,
    private val pushTokenRegistrar: PushTokenRegistrar,
    private val localePreferences: LocalePreferences,
) : AuthRepository {

    override val currentUser: Flow<User?> = sessionManager.session.map { it?.user }

    override val observeSession: Flow<UserSession?> = sessionManager.session.map { context ->
        context?.let {
            UserSession(
                user = it.user,
                roles = it.roles,
                permissions = it.permissions,
                accessibleModules = it.accessibleModules,
                loadedAtMillis = it.loadedAtMillis,
                source = it.source,
            )
        }
    }

    override val isLoggedIn: Flow<Boolean> = sessionManager.session.map { it != null }

    override suspend fun login(
        mobile: String,
        password: String,
        rememberLogin: Boolean,
    ): Result<UserSession> {
        return when (val result = safeApiCall {
            authApi.login(LoginRequest(mobile = mobile, password = password))
        }) {
            is NetworkResult.Success -> {
                val tokens = result.data.data
                tokenStorage.saveTokens(tokens.accessToken, tokens.refreshToken)
                authPreferences.setRememberLogin(rememberLogin)
                sessionManager.updateFromLogin(tokens, SessionSource.LOGIN)
                val session = sessionMapper.fromTokenResponse(tokens, SessionSource.LOGIN)
                authPreferences.saveUser(session.user)
                syncLocaleFromUser(session.user)
                pushTokenRegistrar.registerCurrentToken()
                Result.Success(session)
            }

            is NetworkResult.Error -> Result.Error(result.message)
        }
    }

    override suspend fun sendPhoneOtp(
        activity: android.app.Activity,
        mobile: String,
    ): Result<PhoneVerificationResult> {
        return try {
            Result.Success(
                firebasePhoneAuthService.sendVerificationCode(
                    activity = activity,
                    e164Phone = toE164IndianMobile(mobile),
                ),
            )
        } catch (exception: Exception) {
            Result.Error(exception.message ?: "Failed to send OTP")
        }
    }

    override suspend fun completeFirebaseOtpLogin(
        verificationId: String,
        otp: String,
        rememberLogin: Boolean,
    ): Result<UserSession> {
        return try {
            val firebaseToken = firebasePhoneAuthService.signInAndGetIdToken(verificationId, otp)
            exchangeFirebaseLogin(firebaseToken, rememberLogin)
        } catch (exception: Exception) {
            Result.Error(exception.message ?: "OTP verification failed")
        }
    }

    override suspend fun exchangeFirebaseLogin(
        firebaseIdToken: String,
        rememberLogin: Boolean,
    ): Result<UserSession> = exchangeFirebaseToken(firebaseIdToken, rememberLogin)

    private suspend fun exchangeFirebaseToken(
        firebaseIdToken: String,
        rememberLogin: Boolean,
    ): Result<UserSession> {
        tokenStorage.clearTokens()
        return when (
            val result = safeApiCall {
                authApi.firebaseLogin("Bearer $firebaseIdToken")
            }
        ) {
            is NetworkResult.Success -> {
                val tokens = result.data.data
                tokenStorage.saveTokens(tokens.accessToken, tokens.refreshToken)
                authPreferences.setRememberLogin(rememberLogin)
                sessionManager.updateFromLogin(tokens, SessionSource.LOGIN)
                val session = sessionMapper.fromTokenResponse(tokens, SessionSource.LOGIN)
                authPreferences.saveUser(session.user)
                firebasePhoneAuthService.signOutFirebase()
                syncLocaleFromUser(session.user)
                pushTokenRegistrar.registerCurrentToken()
                Result.Success(session)
            }

            is NetworkResult.Error -> {
                firebasePhoneAuthService.signOutFirebase()
                Result.Error(result.message)
            }
        }
    }

    override suspend fun refreshToken(): Result<Unit> {
        val refreshToken = tokenStorage.getRefreshToken()
            ?: return Result.Error("No refresh token available")

        return when (val result = safeApiCall {
            authApi.refreshToken(RefreshTokenRequest(refreshToken))
        }) {
            is NetworkResult.Success -> {
                val tokens = result.data.data
                tokenStorage.saveTokens(tokens.accessToken, tokens.refreshToken)
                sessionManager.updateFromLogin(tokens, SessionSource.REFRESH)
                tokens.user?.let {
                    val session = sessionMapper.fromTokenResponse(tokens, SessionSource.REFRESH)
                    authPreferences.saveUser(session.user)
                    syncLocaleFromUser(session.user)
                }
                Result.Success(Unit)
            }

            is NetworkResult.Error -> {
                clearLocalSession(clearRememberLogin = false)
                Result.Error(result.message)
            }
        }
    }

    override suspend fun refreshProfile(): Result<Unit> {
        if (!tokenStorage.hasValidSession()) {
            return Result.Error("Not authenticated")
        }

        return when (val result = safeApiCall { authApi.authMe() }) {
            is NetworkResult.Success -> {
                val me = result.data.data
                sessionManager.updateFromAuthMe(me, SessionSource.RESUME)
                val session = sessionMapper.fromAuthMeResponse(me, SessionSource.RESUME)
                authPreferences.saveUser(session.user)
                syncLocaleFromUser(session.user)
                Result.Success(Unit)
            }
            is NetworkResult.Error -> Result.Error(result.message)
        }
    }

    override suspend fun logout(): Result<Unit> {
        pushTokenRegistrar.revokeCurrentToken()
        val refreshToken = tokenStorage.getRefreshToken()
        if (!refreshToken.isNullOrBlank()) {
            safeApiCall {
                authApi.logout(RefreshTokenRequest(refreshToken))
            }
        }
        clearLocalSession(clearRememberLogin = true)
        firebasePhoneAuthService.signOutFirebase()
        return Result.Success(Unit)
    }

    override suspend fun restoreSession(): Result<UserSession?> {
        val rememberLogin = authPreferences.isRememberLoginEnabled()
        if (!rememberLogin) {
            clearLocalSession(clearRememberLogin = false)
            return Result.Success(null)
        }

        if (!tokenStorage.hasValidSession()) {
            clearLocalSession(clearRememberLogin = false)
            return Result.Success(null)
        }

        sessionManager.restore()?.let { context ->
            authPreferences.saveUser(context.user)
            pushTokenRegistrar.registerCurrentToken()
            return Result.Success(
                UserSession(
                    user = context.user,
                    roles = context.roles,
                    permissions = context.permissions,
                    accessibleModules = context.accessibleModules,
                    loadedAtMillis = context.loadedAtMillis,
                    source = context.source,
                ),
            )
        }

        return when (refreshToken()) {
            is Result.Success -> {
                val context = sessionManager.session.value
                pushTokenRegistrar.registerCurrentToken()
                Result.Success(
                    context?.let {
                        UserSession(
                            user = it.user,
                            roles = it.roles,
                            permissions = it.permissions,
                            accessibleModules = it.accessibleModules,
                            loadedAtMillis = it.loadedAtMillis,
                            source = it.source,
                        )
                    },
                )
            }
            is Result.Error -> Result.Success(null)
            is Result.Loading -> Result.Success(null)
        }
    }

    private suspend fun syncLocaleFromUser(user: User) {
        val preferred = user.preferredLocale ?: return
        val normalized = LocalePreferences.normalize(preferred)
        if (localePreferences.getLocaleTag() != normalized) {
            localePreferences.setLocaleTag(normalized)
        }
    }

    private suspend fun clearLocalSession(clearRememberLogin: Boolean) {
        tokenStorage.clearTokens()
        authPreferences.clearSessionPreferences()
        sessionManager.clear()
        if (clearRememberLogin) {
            authPreferences.setRememberLogin(false)
        }
    }
}
