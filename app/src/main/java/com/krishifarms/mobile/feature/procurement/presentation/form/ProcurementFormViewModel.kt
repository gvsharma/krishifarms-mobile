package com.krishifarms.mobile.feature.procurement.presentation.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishifarms.mobile.feature.masterdata.data.LocationRepository
import com.krishifarms.mobile.feature.procurement.domain.ProcurementDraftExtras
import com.krishifarms.mobile.feature.procurement.domain.ProcurementDraftExtrasCodec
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
    private val locationRepository: LocationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProcurementFormUiState())
    val uiState: StateFlow<ProcurementFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val districts = locationRepository.listDistricts().getOrDefault(emptyList())
            repository.loadReferenceData().fold(
                onSuccess = { data ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            farmers = data.farmers,
                            cropOptions = data.crops,
                            buyers = data.buyers,
                            districts = districts,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            districts = districts,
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
        val crop = _uiState.value.cropOptions.find { it.id == cropTypeId }
        val defaultMoisture = crop?.defaultMoisturePct?.let { formatDecimal(it) }.orEmpty()
        _uiState.update {
            it.copy(
                selectedCropTypeId = cropTypeId,
                moisture = if (it.moisture.isBlank()) defaultMoisture else it.moisture,
                validationErrors = it.validationErrors - "crop",
            )
        }
    }

    fun onBuyerSelected(buyerId: String?) {
        _uiState.update { it.copy(selectedBuyerId = buyerId) }
    }

    fun onDistrictSelected(districtId: String?) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedDistrictId = districtId,
                    selectedMandalId = null,
                    selectedVillageId = null,
                    mandals = emptyList(),
                    villages = emptyList(),
                    locationLoading = districtId != null,
                )
            }
            if (districtId == null) return@launch
            val mandals = locationRepository.listMandals(districtId).getOrDefault(emptyList())
            _uiState.update { it.copy(mandals = mandals, locationLoading = false) }
        }
    }

    fun onMandalSelected(mandalId: String?) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedMandalId = mandalId,
                    selectedVillageId = null,
                    villages = emptyList(),
                    locationLoading = mandalId != null,
                )
            }
            if (mandalId == null) return@launch
            val villages = locationRepository.listVillages(mandalId).getOrDefault(emptyList())
            _uiState.update { it.copy(villages = villages, locationLoading = false) }
        }
    }

    fun onVillageSelected(villageId: String?) {
        _uiState.update { it.copy(selectedVillageId = villageId) }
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

    fun onMoistureChanged(value: String) {
        if (isValidDecimal(value)) {
            _uiState.update { it.copy(moisture = value) }
        }
    }

    fun onRateChanged(value: String) {
        if (isValidDecimal(value)) {
            _uiState.update { it.copy(rate = value) }
        }
    }

    fun onPaymentTermsChanged(value: String) {
        _uiState.update {
            it.copy(
                paymentTerms = value,
                paymentTermsCustom = if (value == "custom") it.paymentTermsCustom else "",
            )
        }
    }

    fun onPaymentTermsCustomChanged(value: String) {
        _uiState.update { it.copy(paymentTermsCustom = value) }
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
        val villageId = state.effectiveVillageId.orEmpty()
        if (villageId.isBlank()) {
            _uiState.update {
                it.copy(validationErrors = it.validationErrors + ("village" to "required"))
            }
            return
        }

        val extras = ProcurementDraftExtras(
            buyerId = state.selectedBuyer?.id,
            buyerName = state.selectedBuyer?.name,
            paymentTerms = state.paymentTerms.ifBlank { null },
            paymentTermsCustom = state.paymentTermsCustom.ifBlank { null },
            moisturePct = state.moisture.ifBlank { null },
            ratePerQuintal = state.rate.ifBlank { null },
        )
        val notes = ProcurementDraftExtrasCodec.mergeIntoNotes("", extras)

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = repository.createProcurement(
                CreateProcurementInput(
                    farmerId = farmer.id,
                    farmerServerId = farmer.id,
                    cropTypeId = crop.id,
                    cropName = crop.name,
                    villageId = villageId,
                    villageName = state.effectiveVillageName.ifBlank { farmer.village },
                    bags = state.bags.toInt(),
                    weight = state.weight.toDouble(),
                    moisture = state.moisture.toDoubleOrNull() ?: 0.0,
                    rate = state.rate.toDoubleOrNull() ?: 0.0,
                    notes = notes,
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

    private fun formatDecimal(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
}
