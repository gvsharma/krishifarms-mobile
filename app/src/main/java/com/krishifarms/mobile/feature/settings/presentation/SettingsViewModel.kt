package com.krishifarms.mobile.feature.settings.presentation

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishifarms.mobile.BuildConfig
import com.krishifarms.mobile.core.locale.LocalePreferences
import com.krishifarms.mobile.core.network.DeviceIdStore
import com.krishifarms.mobile.core.network.NetworkResult
import com.krishifarms.mobile.core.network.safeApiCall
import com.krishifarms.mobile.core.security.rbac.Permission
import com.krishifarms.mobile.core.security.rbac.RoleLabels
import com.krishifarms.mobile.core.security.session.SessionManager
import com.krishifarms.mobile.feature.legal.data.remote.LegalApi
import com.krishifarms.mobile.feature.users.data.dto.SessionDto
import com.krishifarms.mobile.feature.users.data.dto.UserSelfUpdateRequest
import com.krishifarms.mobile.feature.users.data.remote.UsersApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DeviceSessionUi(
    val id: String,
    val deviceId: String?,
    val createdAt: String,
    val isThisDevice: Boolean,
)

data class SettingsUiState(
    val userName: String = "",
    val userMobile: String = "",
    val rolesLabel: String = "",
    val deviceId: String = "",
    val deviceModel: String = Build.MODEL.orEmpty(),
    val androidVersion: String = Build.VERSION.RELEASE.orEmpty(),
    val appVersion: String = BuildConfig.VERSION_NAME,
    val localeTag: String = LocalePreferences.DEFAULT_LOCALE,
    val sessions: List<DeviceSessionUi> = emptyList(),
    val sessionsLoading: Boolean = false,
    val sessionsError: String? = null,
    val localeUpdating: Boolean = false,
    val canOpenAdmin: Boolean = false,
    val privacyPolicyUrl: String = SettingsViewModel.DEFAULT_PRIVACY_URL,
    val deleteAccountLoading: Boolean = false,
    val deleteAccountError: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val deviceIdStore: DeviceIdStore,
    private val localePreferences: LocalePreferences,
    private val usersApi: UsersApi,
    private val legalApi: LegalApi,
    @dagger.hilt.android.qualifiers.ApplicationContext private val appContext: android.content.Context,
) : ViewModel() {

    private val deviceId = deviceIdStore.getDeviceId()
    private val extraState = MutableStateFlow(
        ExtraSettingsState(
            localeTag = LocalePreferences.DEFAULT_LOCALE,
            sessions = emptyList(),
            sessionsLoading = true,
            sessionsError = null,
            localeUpdating = false,
            privacyPolicyUrl = DEFAULT_PRIVACY_URL,
            deleteAccountLoading = false,
            deleteAccountError = null,
        ),
    )

    private val _accountDeleted = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val accountDeleted: SharedFlow<Unit> = _accountDeleted.asSharedFlow()

    val uiState: StateFlow<SettingsUiState> = combine(
        sessionManager.session,
        localePreferences.localeTag,
        extraState,
    ) { context, localeTag, extras ->
        SettingsUiState(
            userName = context?.user?.name.orEmpty(),
            userMobile = context?.user?.mobile.orEmpty(),
            rolesLabel = context?.roles
                ?.let { RoleLabels.formatRoles(appContext, it) }
                ?.ifBlank { RoleLabels.displayName(appContext, context.user.role.orEmpty()) }
                .orEmpty(),
            deviceId = deviceId,
            deviceModel = Build.MODEL.orEmpty(),
            androidVersion = Build.VERSION.RELEASE.orEmpty(),
            appVersion = BuildConfig.VERSION_NAME,
            localeTag = localeTag,
            sessions = extras.sessions,
            sessionsLoading = extras.sessionsLoading,
            sessionsError = extras.sessionsError,
            localeUpdating = extras.localeUpdating,
            canOpenAdmin = context?.permissions?.any {
                it == Permission.SETTINGS_MANAGE || it == Permission.USER_MANAGE
            } == true || context?.roles?.any { it == "OWNER" || it == "MANAGER" } == true,
            privacyPolicyUrl = extras.privacyPolicyUrl,
            deleteAccountLoading = extras.deleteAccountLoading,
            deleteAccountError = extras.deleteAccountError,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        SettingsUiState(deviceId = deviceId),
    )

    init {
        viewModelScope.launch {
            extraState.update {
                it.copy(localeTag = localePreferences.getLocaleTag())
            }
            loadPrivacyPolicyUrl()
            loadSessions()
        }
    }

    fun setLocale(tag: String) {
        if (extraState.value.localeUpdating) return
        viewModelScope.launch {
            extraState.update { it.copy(localeUpdating = true) }
            val normalized = LocalePreferences.normalize(tag)
            localePreferences.setLocaleTag(normalized)
            safeApiCall {
                usersApi.updateMe(UserSelfUpdateRequest(preferredLocale = normalized))
            }
            extraState.update { it.copy(localeUpdating = false) }
        }
    }

    fun refreshSessions() {
        viewModelScope.launch { loadSessions() }
    }

    fun revokeSession(sessionId: String) {
        viewModelScope.launch {
            when (val result = safeApiCall { usersApi.revokeSession(sessionId) }) {
                is NetworkResult.Success -> loadSessions()
                is NetworkResult.Error -> {
                    val message = result.message
                    extraState.update { it.copy(sessionsError = message) }
                }
            }
        }
    }

    fun deleteMyAccount() {
        if (extraState.value.deleteAccountLoading) return
        viewModelScope.launch {
            extraState.update { it.copy(deleteAccountLoading = true, deleteAccountError = null) }
            when (val result = safeApiCall { usersApi.deleteMyAccount() }) {
                is NetworkResult.Success -> {
                    sessionManager.clear()
                    extraState.update { it.copy(deleteAccountLoading = false) }
                    _accountDeleted.emit(Unit)
                }
                is NetworkResult.Error -> {
                    extraState.update {
                        it.copy(
                            deleteAccountLoading = false,
                            deleteAccountError = result.message,
                        )
                    }
                }
            }
        }
    }

    fun clearDeleteAccountError() {
        extraState.update { it.copy(deleteAccountError = null) }
    }

    private suspend fun loadPrivacyPolicyUrl() {
        when (val result = safeApiCall { legalApi.getPrivacy() }) {
            is NetworkResult.Success -> {
                val url = result.data.data.url.trim()
                extraState.update {
                    it.copy(privacyPolicyUrl = url.ifBlank { DEFAULT_PRIVACY_URL })
                }
            }
            is NetworkResult.Error -> {
                extraState.update { it.copy(privacyPolicyUrl = DEFAULT_PRIVACY_URL) }
            }
        }
    }

    private suspend fun loadSessions() {
        extraState.update { it.copy(sessionsLoading = true, sessionsError = null) }
        when (val result = safeApiCall { usersApi.listMySessions() }) {
            is NetworkResult.Success -> {
                val items = result.data.data.items.map { it.toUi(deviceId) }
                extraState.update {
                    it.copy(
                        sessions = items,
                        sessionsLoading = false,
                        sessionsError = null,
                    )
                }
            }
            is NetworkResult.Error -> {
                extraState.update {
                    it.copy(
                        sessionsLoading = false,
                        sessionsError = result.message,
                    )
                }
            }
        }
    }

    private fun SessionDto.toUi(thisDeviceId: String): DeviceSessionUi = DeviceSessionUi(
        id = id,
        deviceId = deviceId,
        createdAt = createdAt,
        isThisDevice = !deviceId.isNullOrBlank() && deviceId == thisDeviceId,
    )

    private data class ExtraSettingsState(
        val localeTag: String,
        val sessions: List<DeviceSessionUi>,
        val sessionsLoading: Boolean,
        val sessionsError: String?,
        val localeUpdating: Boolean,
        val privacyPolicyUrl: String,
        val deleteAccountLoading: Boolean,
        val deleteAccountError: String?,
    )

    companion object {
        const val DEFAULT_PRIVACY_URL = "https://krishifarms-privacy.vercel.app"
    }
}
