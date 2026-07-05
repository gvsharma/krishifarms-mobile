package com.krishifarms.mobile.feature.procurement.presentation.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishifarms.mobile.feature.procurement.domain.repository.CreateProcurementInput
import com.krishifarms.mobile.feature.procurement.domain.repository.ProcurementRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProcurementFormViewModel @Inject constructor(
    private val repository: ProcurementRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProcurementFormUiState())
    val uiState: StateFlow<ProcurementFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.loadReferenceData().fold(
                onSuccess = { (farmers, crops) ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            farmers = farmers,
                            cropOptions = crops,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message,
                        )
                    }
                },
            )
        }
    }

    fun onFarmerSelected(farmerId: String) {
        _uiState.update {
            it.copy(
                selectedFarmerId = farmerId,
                validationErrors = it.validationErrors - "farmer",
            )
        }
    }

    fun onCropSelected(cropTypeId: String) {
        _uiState.update {
            it.copy(
                selectedCropTypeId = cropTypeId,
                validationErrors = it.validationErrors - "crop",
            )
        }
    }

    fun onBagsChanged(value: String) {
        if (value.isEmpty() || value.all { it.isDigit() }) {
            _uiState.update { it.copy(bags = value, validationErrors = it.validationErrors - "bags") }
        }
    }

    fun onWeightChanged(value: String) {
        if (isValidDecimal(value)) {
            _uiState.update { it.copy(weight = value, validationErrors = it.validationErrors - "weight") }
        }
    }

    fun save() {
        val state = _uiState.value
        val errors = validate(state)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(validationErrors = errors) }
            return
        }

        val farmer = state.selectedFarmer!!
        val crop = state.selectedCrop!!

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = repository.createProcurement(
                CreateProcurementInput(
                    farmerId = farmer.id,
                    farmerServerId = farmer.id,
                    cropTypeId = crop.id,
                    cropName = crop.name,
                    villageId = farmer.villageId,
                    villageName = farmer.village,
                    bags = state.bags.toInt(),
                    weight = state.weight.toDouble(),
                ),
            )
            result.fold(
                onSuccess = { id ->
                    repository.syncPending()
                    _uiState.update {
                        it.copy(isSaving = false, saveSuccess = true, savedProcurementId = id)
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = error.message)
                    }
                },
            )
        }
    }

    private fun validate(state: ProcurementFormUiState): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (state.selectedFarmerId.isNullOrBlank()) errors["farmer"] = "required"
        if (state.selectedCropTypeId.isNullOrBlank()) errors["crop"] = "required"
        if (state.bags.isBlank() || state.bags.toIntOrNull() == null || state.bags.toInt() <= 0) {
            errors["bags"] = "required"
        }
        if (state.weight.isBlank() || state.weight.toDoubleOrNull() == null || state.weight.toDouble() <= 0) {
            errors["weight"] = "required"
        }
        return errors
    }

    private fun isValidDecimal(value: String): Boolean {
        if (value.isEmpty()) return true
        return value.matches(Regex("^\\d*(\\.\\d{0,2})?$"))
    }
}
