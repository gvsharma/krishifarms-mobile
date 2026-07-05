package com.krishifarms.mobile.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishifarms.mobile.BuildConfig
import com.krishifarms.mobile.core.network.DeviceIdStore
import com.krishifarms.mobile.core.security.session.SessionManager
import com.krishifarms.mobile.core.security.session.UserContext
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class SettingsUiState(
    val userName: String = "",
    val userMobile: String = "",
    val rolesLabel: String = "",
    val deviceId: String = "",
    val appVersion: String = "",
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    sessionManager: SessionManager,
    deviceIdStore: DeviceIdStore,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = sessionManager.session
        .map { context -> context.toSettingsUiState(deviceIdStore.getDeviceId()) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            SettingsUiState(
                deviceId = deviceIdStore.getDeviceId(),
                appVersion = BuildConfig.VERSION_NAME,
            ),
        )

    private fun UserContext?.toSettingsUiState(deviceId: String): SettingsUiState {
        if (this == null) {
            return SettingsUiState(
                deviceId = deviceId,
                appVersion = BuildConfig.VERSION_NAME,
            )
        }
        return SettingsUiState(
            userName = user.name,
            userMobile = user.mobile,
            rolesLabel = roles.joinToString(", ").ifBlank { user.role.orEmpty() },
            deviceId = deviceId,
            appVersion = BuildConfig.VERSION_NAME,
        )
    }
}
