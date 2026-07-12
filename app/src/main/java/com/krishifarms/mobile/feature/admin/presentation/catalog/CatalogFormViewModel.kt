package com.krishifarms.mobile.feature.admin.presentation.catalog

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishifarms.mobile.core.network.NetworkResult
import com.krishifarms.mobile.feature.admin.data.dto.*
import com.krishifarms.mobile.feature.admin.domain.AdminCatalogType
import com.krishifarms.mobile.feature.admin.domain.repository.AdminRepository
import com.krishifarms.mobile.feature.admin.navigation.AdminRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CatalogFormUiState(
    val catalogType: AdminCatalogType? = null,
    val itemId: String? = null,
    val name: String = "",
    val code: String = "",
    val phone: String = "",
    val category: String = "",
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class CatalogFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val adminRepository: AdminRepository,
) : ViewModel() {

    private val catalogTypeKey: String = checkNotNull(savedStateHandle[AdminRoutes.ARG_CATALOG_TYPE])
    private val catalogType: AdminCatalogType = AdminCatalogType.fromRouteKey(catalogTypeKey)!!
    private val itemId: String? = savedStateHandle[AdminRoutes.ARG_ITEM_ID]
    private val initialName: String = savedStateHandle["initialName"] ?: ""
    private val initialCode: String = savedStateHandle["initialCode"] ?: ""

    private val _uiState = MutableStateFlow(
        CatalogFormUiState(
            catalogType = catalogType,
            itemId = itemId,
            name = initialName,
            code = initialCode,
        ),
    )
    val uiState: StateFlow<CatalogFormUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }
    fun onCodeChange(value: String) = _uiState.update { it.copy(code = value) }
    fun onPhoneChange(value: String) = _uiState.update { it.copy(phone = value) }
    fun onCategoryChange(value: String) = _uiState.update { it.copy(category = value) }

    fun save() {
        val state = _uiState.value
        if (state.name.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (state.itemId == null) create(state) else update(state)
            when (result) {
                is NetworkResult.Success -> _uiState.update { it.copy(isSaving = false, saved = true) }
                is NetworkResult.Error -> _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
            }
        }
    }

    private suspend fun create(state: CatalogFormUiState): NetworkResult<*> = when (catalogType) {
        AdminCatalogType.CROP_TYPES ->
            adminRepository.createCropType(CropTypeWriteRequest(state.name, state.code.ifBlank { null }))
        AdminCatalogType.VEHICLE_TYPES ->
            adminRepository.createVehicleType(VehicleTypeWriteRequest(state.name, state.code.ifBlank { null }))
        AdminCatalogType.ACTIVITY_TYPES ->
            adminRepository.createActivityType(
                ActivityTypeWriteRequest(state.name, state.code.ifBlank { null }, serviceCategory = state.category.ifBlank { null }),
            )
        AdminCatalogType.BUYERS ->
            adminRepository.createBuyer(BuyerWriteRequest(state.name, state.phone.ifBlank { null }))
        AdminCatalogType.AGENTS ->
            adminRepository.createAgent(FieldAgentWriteRequest(state.name, state.phone.ifBlank { null }))
        AdminCatalogType.EXPENSE_CATEGORIES ->
            adminRepository.createExpenseCategory(ExpenseCategoryWriteRequest(state.name, state.category.ifBlank { null }))
        AdminCatalogType.PAYMENT_MODES ->
            adminRepository.createPaymentMode(PaymentModeWriteRequest(state.code.ifBlank { null }, state.name))
        AdminCatalogType.VILLAGES -> NetworkResult.Error("Read only")
    }

    private suspend fun update(state: CatalogFormUiState): NetworkResult<*> {
        val id = state.itemId ?: return NetworkResult.Error("Missing id")
        return when (catalogType) {
            AdminCatalogType.CROP_TYPES ->
                adminRepository.updateCropType(id, CropTypeWriteRequest(state.name))
            AdminCatalogType.VEHICLE_TYPES ->
                adminRepository.updateVehicleType(id, VehicleTypeWriteRequest(state.name))
            AdminCatalogType.ACTIVITY_TYPES ->
                adminRepository.updateActivityType(id, ActivityTypeWriteRequest(state.name, serviceCategory = state.category.ifBlank { null }))
            AdminCatalogType.BUYERS ->
                adminRepository.updateBuyer(id, BuyerWriteRequest(state.name, state.phone.ifBlank { null }))
            AdminCatalogType.AGENTS ->
                adminRepository.updateAgent(id, FieldAgentWriteRequest(state.name, state.phone.ifBlank { null }))
            AdminCatalogType.EXPENSE_CATEGORIES ->
                adminRepository.updateExpenseCategory(id, ExpenseCategoryWriteRequest(state.name, state.category.ifBlank { null }))
            AdminCatalogType.PAYMENT_MODES ->
                adminRepository.updatePaymentMode(id, PaymentModeWriteRequest(name = state.name))
            AdminCatalogType.VILLAGES -> NetworkResult.Error("Read only")
        }
    }
}
