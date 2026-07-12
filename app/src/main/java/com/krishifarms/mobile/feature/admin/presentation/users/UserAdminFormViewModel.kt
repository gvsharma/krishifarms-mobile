package com.krishifarms.mobile.feature.admin.presentation.users

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishifarms.mobile.core.network.NetworkResult
import com.krishifarms.mobile.feature.admin.data.dto.AdminUserCreateRequest
import com.krishifarms.mobile.feature.admin.data.dto.AdminUserUpdateRequest
import com.krishifarms.mobile.feature.admin.data.dto.RoleDto
import com.krishifarms.mobile.feature.admin.domain.repository.AdminRepository
import com.krishifarms.mobile.feature.admin.navigation.AdminRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UserAdminFormUiState(
    val userId: String? = null,
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val roleId: String = "",
    val locale: String = "en",
    val isActive: Boolean = true,
    val roles: List<RoleDto> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class UserAdminFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val adminRepository: AdminRepository,
) : ViewModel() {

    private val userId: String? = savedStateHandle[AdminRoutes.ARG_USER_ID]

    private val _uiState = MutableStateFlow(UserAdminFormUiState(userId = userId))
    val uiState: StateFlow<UserAdminFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val rolesResult = adminRepository.listRoles()
            val roles = (rolesResult as? NetworkResult.Success)?.data.orEmpty()
            if (userId != null) {
                val usersResult = adminRepository.listUsers()
                val user = (usersResult as? NetworkResult.Success)?.data?.firstOrNull { it.id == userId }
                if (user != null) {
                    _uiState.update {
                        it.copy(
                            fullName = user.fullName,
                            email = user.email.orEmpty(),
                            phone = user.phone.orEmpty(),
                            roleId = user.role.id,
                            locale = user.preferredLocale,
                            isActive = user.isActive,
                            roles = roles,
                            isLoading = false,
                        )
                    }
                } else {
                    _uiState.update { it.copy(roles = roles, isLoading = false, errorMessage = "User not found") }
                }
            } else {
                _uiState.update { it.copy(roles = roles, roleId = roles.firstOrNull()?.id.orEmpty(), isLoading = false) }
            }
        }
    }

    fun onFullNameChange(value: String) = _uiState.update { it.copy(fullName = value) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value) }
    fun onPhoneChange(value: String) = _uiState.update { it.copy(phone = value) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value) }
    fun onRoleChange(value: String) = _uiState.update { it.copy(roleId = value) }
    fun onLocaleChange(value: String) = _uiState.update { it.copy(locale = value) }
    fun onActiveChange(value: Boolean) = _uiState.update { it.copy(isActive = value) }

    fun save() {
        val state = _uiState.value
        if (state.fullName.isBlank() || state.roleId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (state.userId == null) {
                adminRepository.createUser(
                    AdminUserCreateRequest(
                        fullName = state.fullName.trim(),
                        roleId = state.roleId,
                        email = state.email.trim().ifBlank { null },
                        phone = state.phone.trim().ifBlank { null },
                        password = state.password.trim().ifBlank { null },
                        preferredLocale = state.locale,
                    ),
                )
            } else {
                adminRepository.updateUser(
                    state.userId,
                    AdminUserUpdateRequest(
                        fullName = state.fullName.trim(),
                        phone = state.phone.trim().ifBlank { null },
                        roleId = state.roleId,
                        preferredLocale = state.locale,
                        isActive = state.isActive,
                        password = state.password.trim().ifBlank { null },
                    ),
                )
            }
            when (result) {
                is NetworkResult.Success -> _uiState.update { it.copy(isSaving = false, saved = true) }
                is NetworkResult.Error -> _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
            }
        }
    }
}
