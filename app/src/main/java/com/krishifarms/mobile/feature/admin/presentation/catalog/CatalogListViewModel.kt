package com.krishifarms.mobile.feature.admin.presentation.catalog

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishifarms.mobile.core.network.NetworkResult
import com.krishifarms.mobile.core.security.rbac.PermissionManager
import com.krishifarms.mobile.feature.admin.domain.AdminCatalogType
import com.krishifarms.mobile.feature.admin.domain.repository.AdminRepository
import com.krishifarms.mobile.feature.admin.domain.repository.CatalogListRow
import com.krishifarms.mobile.feature.admin.navigation.AdminRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CatalogListUiState(
    val catalogType: AdminCatalogType? = null,
    val items: List<CatalogListRow> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val canCreate: Boolean = false,
    val canDelete: Boolean = false,
)

@HiltViewModel
class CatalogListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val adminRepository: AdminRepository,
    private val permissionManager: PermissionManager,
) : ViewModel() {

    private val catalogTypeKey: String = checkNotNull(savedStateHandle[AdminRoutes.ARG_CATALOG_TYPE])
    private val catalogType: AdminCatalogType = AdminCatalogType.fromRouteKey(catalogTypeKey)!!

    private val _uiState = MutableStateFlow(
        CatalogListUiState(
            catalogType = catalogType,
            canCreate = catalogType.supportsCreate && permissionManager.has(com.krishifarms.mobile.core.security.rbac.Permission.SETTINGS_MANAGE),
            canDelete = catalogType.supportsDelete && isOwner(),
        ),
    )
    val uiState: StateFlow<CatalogListUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.items.isEmpty(), isRefreshing = it.items.isNotEmpty()) }
            when (val result = adminRepository.listCatalog(catalogType)) {
                is NetworkResult.Success ->
                    _uiState.update {
                        it.copy(items = result.data, isLoading = false, isRefreshing = false, errorMessage = null)
                    }
                is NetworkResult.Error ->
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, errorMessage = result.message)
                    }
            }
        }
    }

    fun deleteItem(id: String) {
        if (!isOwner()) return
        viewModelScope.launch {
            val result = when (catalogType) {
                AdminCatalogType.CROP_TYPES -> adminRepository.deleteCropType(id)
                AdminCatalogType.VEHICLE_TYPES -> adminRepository.deleteVehicleType(id)
                AdminCatalogType.ACTIVITY_TYPES -> adminRepository.deleteActivityType(id)
                AdminCatalogType.BUYERS -> adminRepository.deleteBuyer(id)
                AdminCatalogType.AGENTS -> adminRepository.deleteAgent(id)
                AdminCatalogType.EXPENSE_CATEGORIES -> adminRepository.deleteExpenseCategory(id)
                AdminCatalogType.PAYMENT_MODES -> adminRepository.deletePaymentMode(id)
                AdminCatalogType.VILLAGES -> return@launch
            }
            if (result is NetworkResult.Success) refresh()
        }
    }

    private fun isOwner(): Boolean =
        permissionManager.userContext.value?.roles?.contains("OWNER") == true
}
