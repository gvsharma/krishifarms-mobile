package com.krishifarms.mobile.feature.admin.presentation.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishifarms.mobile.core.network.NetworkResult
import com.krishifarms.mobile.core.security.rbac.PermissionManager
import com.krishifarms.mobile.feature.admin.data.dto.AdminUserDto
import com.krishifarms.mobile.feature.admin.domain.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UserAdminListUiState(
    val users: List<AdminUserDto> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val canCreate: Boolean = false,
    val canDelete: Boolean = false,
    val currentUserId: String? = null,
)

@HiltViewModel
class UserAdminListViewModel @Inject constructor(
    private val adminRepository: AdminRepository,
    private val permissionManager: PermissionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        UserAdminListUiState(
            canCreate = permissionManager.has(com.krishifarms.mobile.core.security.rbac.Permission.USER_MANAGE),
            canDelete = permissionManager.userContext.value?.roles?.contains("OWNER") == true,
            currentUserId = permissionManager.userContext.value?.user?.id,
        ),
    )
    val uiState: StateFlow<UserAdminListUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.users.isEmpty(),
                    isRefreshing = it.users.isNotEmpty(),
                    canDelete = permissionManager.userContext.value?.roles?.contains("OWNER") == true,
                    currentUserId = permissionManager.userContext.value?.user?.id,
                )
            }
            when (val result = adminRepository.listUsers()) {
                is NetworkResult.Success ->
                    _uiState.update {
                        it.copy(users = result.data, isLoading = false, isRefreshing = false, errorMessage = null)
                    }
                is NetworkResult.Error ->
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, errorMessage = result.message)
                    }
            }
        }
    }

    fun deleteUser(id: String) {
        if (!uiState.value.canDelete) return
        if (id == uiState.value.currentUserId) return
        viewModelScope.launch {
            when (val result = adminRepository.deleteUser(id)) {
                is NetworkResult.Success -> refresh()
                is NetworkResult.Error ->
                    _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }
}
