package com.krishifarms.mobile.feature.auth.presentation

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishifarms.mobile.core.common.Constants
import com.krishifarms.mobile.core.common.Result
import com.krishifarms.mobile.core.security.session.SessionManager
import com.krishifarms.mobile.feature.auth.data.firebase.PhoneVerificationResult
import com.krishifarms.mobile.feature.auth.domain.repository.AuthRepository
import com.krishifarms.mobile.feature.auth.presentation.login.AuthValidationError
import com.krishifarms.mobile.feature.auth.presentation.login.LoginStep
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SessionState {
    data object Loading : SessionState
    data object Authenticated : SessionState
    data object Unauthenticated : SessionState
}

sealed interface LoginUiState {
    data class Form(
        val mobile: String = "",
        val otp: String = "",
        val step: LoginStep = LoginStep.MOBILE,
        val verificationId: String? = null,
        val rememberLogin: Boolean = false,
        val mobileError: AuthValidationError? = null,
        val otpError: AuthValidationError? = null,
        val isSubmitting: Boolean = false,
        val errorMessage: String? = null,
    ) : LoginUiState

    data object Success : LoginUiState
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Loading)
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private val _loginUiState = MutableStateFlow<LoginUiState>(LoginUiState.Form())
    val loginUiState: StateFlow<LoginUiState> = _loginUiState.asStateFlow()

    init {
        restoreSession()
    }

    fun onMobileChanged(mobile: String) {
        updateForm {
            copy(
                mobile = mobile.filter { it.isDigit() }.take(Constants.MOBILE_NUMBER_LENGTH),
                mobileError = null,
                errorMessage = null,
            )
        }
    }

    fun onOtpChanged(otp: String) {
        updateForm {
            copy(
                otp = otp.filter { it.isDigit() }.take(Constants.OTP_LENGTH),
                otpError = null,
                errorMessage = null,
            )
        }
    }

    fun onRememberLoginChanged(rememberLogin: Boolean) {
        updateForm { copy(rememberLogin = rememberLogin) }
    }

    fun sendOtp(activity: Activity) {
        val form = currentForm() ?: return
        val mobileError = validateMobile(form.mobile)
        if (mobileError != null) {
            updateForm { copy(mobileError = mobileError) }
            return
        }

        viewModelScope.launch {
            updateForm { copy(isSubmitting = true, errorMessage = null) }

            when (val result = authRepository.sendPhoneOtp(activity, form.mobile)) {
                is Result.Success -> {
                    when (val verification = result.data) {
                        is PhoneVerificationResult.CodeSent -> {
                            updateForm {
                                copy(
                                    step = LoginStep.OTP,
                                    verificationId = verification.verificationId,
                                    isSubmitting = false,
                                    otp = "",
                                )
                            }
                        }

                        is PhoneVerificationResult.AutoVerified -> {
                            completeFirebaseExchange(verification.firebaseIdToken, form.rememberLogin)
                        }
                    }
                }

                is Result.Error -> {
                    updateForm {
                        copy(isSubmitting = false, errorMessage = result.message)
                    }
                }

                is Result.Loading -> Unit
            }
        }
    }

    fun verifyOtpAndLogin() {
        val form = currentForm() ?: return
        val otpError = validateOtp(form.otp)
        val verificationId = form.verificationId

        if (otpError != null) {
            updateForm { copy(otpError = otpError) }
            return
        }
        if (verificationId.isNullOrBlank()) {
            updateForm { copy(errorMessage = "Verification expired. Request OTP again.") }
            return
        }

        viewModelScope.launch {
            updateForm { copy(isSubmitting = true, errorMessage = null) }

            when (
                val result = authRepository.completeFirebaseOtpLogin(
                    verificationId = verificationId,
                    otp = form.otp,
                    rememberLogin = form.rememberLogin,
                )
            ) {
                is Result.Success -> onLoginSuccess()
                is Result.Error -> {
                    updateForm {
                        copy(isSubmitting = false, errorMessage = result.message)
                    }
                }
                is Result.Loading -> Unit
            }
        }
    }

    fun backToMobileStep() {
        updateForm {
            copy(
                step = LoginStep.MOBILE,
                otp = "",
                verificationId = null,
                otpError = null,
                errorMessage = null,
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            sessionManager.clear()
            _sessionState.value = SessionState.Unauthenticated
            _loginUiState.value = LoginUiState.Form()
        }
    }

    fun refreshProfileOnResume() {
        if (_sessionState.value != SessionState.Authenticated) return
        viewModelScope.launch {
            authRepository.refreshProfile()
        }
    }

    private fun restoreSession() {
        viewModelScope.launch {
            _sessionState.value = SessionState.Loading
            when (val result = authRepository.restoreSession()) {
                is Result.Success -> {
                    if (result.data != null) {
                        _loginUiState.value = LoginUiState.Success
                        _sessionState.value = SessionState.Authenticated
                    } else {
                        _sessionState.value = SessionState.Unauthenticated
                    }
                }

                is Result.Error -> {
                    _sessionState.value = SessionState.Unauthenticated
                }

                is Result.Loading -> Unit
            }
        }
    }

    private suspend fun completeFirebaseExchange(firebaseIdToken: String, rememberLogin: Boolean) {
        when (val result = authRepository.exchangeFirebaseLogin(firebaseIdToken, rememberLogin)) {
            is Result.Success -> onLoginSuccess()
            is Result.Error -> {
                updateForm {
                    copy(isSubmitting = false, errorMessage = result.message)
                }
            }
            is Result.Loading -> Unit
        }
    }

    private fun onLoginSuccess() {
        _loginUiState.value = LoginUiState.Success
        _sessionState.value = SessionState.Authenticated
    }

    private fun validateMobile(mobile: String): AuthValidationError? {
        return when {
            mobile.isBlank() -> AuthValidationError.MOBILE_REQUIRED
            mobile.length != Constants.MOBILE_NUMBER_LENGTH ||
                !mobile.all { it.isDigit() } ||
                !mobile.matches(INDIAN_MOBILE_REGEX) -> AuthValidationError.MOBILE_INVALID
            else -> null
        }
    }

    private fun validateOtp(otp: String): AuthValidationError? {
        return when {
            otp.isBlank() -> AuthValidationError.OTP_REQUIRED
            otp.length != Constants.OTP_LENGTH -> AuthValidationError.OTP_INVALID
            else -> null
        }
    }

    private fun updateForm(transform: LoginUiState.Form.() -> LoginUiState.Form) {
        val current = currentForm() ?: return
        _loginUiState.value = current.transform()
    }

    private fun currentForm(): LoginUiState.Form? =
        _loginUiState.value as? LoginUiState.Form

    private companion object {
        val INDIAN_MOBILE_REGEX = Regex("^[6-9]\\d{9}$")
    }
}
