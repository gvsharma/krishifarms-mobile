package com.krishifarms.mobile.feature.fieldservices.presentation.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishifarms.mobile.core.network.NetworkResult
import com.krishifarms.mobile.core.network.safeApiCall
import com.krishifarms.mobile.core.ui.components.LocationOption
import com.krishifarms.mobile.feature.admin.data.remote.AdminApi
import com.krishifarms.mobile.feature.fieldservices.data.remote.dto.FieldServiceFarmerOption
import com.krishifarms.mobile.feature.fieldservices.domain.CropTypeOption
import com.krishifarms.mobile.feature.fieldservices.domain.VehicleTypeOption
import com.krishifarms.mobile.feature.fieldservices.domain.VehicleWorkDetails
import com.krishifarms.mobile.feature.fieldservices.domain.VehicleWorkProfile
import com.krishifarms.mobile.feature.fieldservices.domain.WorkDetailsCodec
import com.krishifarms.mobile.feature.fieldservices.domain.model.FieldServiceCategories
import com.krishifarms.mobile.feature.fieldservices.domain.repository.CreateFieldServiceInput
import com.krishifarms.mobile.feature.fieldservices.domain.repository.FieldServiceRepository
import com.krishifarms.mobile.feature.masterdata.data.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class FieldServiceFormUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null,
    val categories: List<Pair<String, Int>> = FieldServiceCategories.ALL,
    val selectedCategory: String = "tractor_work",
    val serviceDate: String = "",
    val farmers: List<FieldServiceFarmerOption> = emptyList(),
    val selectedFarmerId: String? = null,
    val vehicleTypes: List<VehicleTypeOption> = emptyList(),
    val selectedVehicleTypeId: String? = null,
    val cropTypes: List<CropTypeOption> = emptyList(),
    val totalAmount: String = "",
    val dieselAmount: String = "",
    val hours: String = "",
    val comments: String = "",
    // Work details (profile-specific)
    val workCropCode: String = "",
    val workCropName: String = "",
    val workAreaAcres: String = "",
    val workCultivationStage: String = "",
    val workTrips: String = "1",
    val workPurpose: String = "",
    val workMaterial: String = "",
    val workLocality: String = "local",
    val workDistanceKm: String = "",
    val workWeightKg: String = "",
    val workGoodsType: String = "",
    val workTonnes: String = "",
    val workLoadingPoint: String = "",
    val workUnloadingPoint: String = "",
    val workLitres: String = "",
    val workSprayType: String = "",
    val districts: List<LocationOption> = emptyList(),
    val mandals: List<LocationOption> = emptyList(),
    val villages: List<LocationOption> = emptyList(),
    val selectedDistrictId: String? = null,
    val selectedMandalId: String? = null,
    val selectedVillageId: String? = null,
    val locationLoading: Boolean = false,
    val validationErrors: Map<String, String> = emptyMap(),
) {
    val selectedFarmer: FieldServiceFarmerOption?
        get() = farmers.firstOrNull { it.id == selectedFarmerId }

    val selectedVillageName: String?
        get() = villages.firstOrNull { it.id == selectedVillageId }?.name

    val selectedVehicle: VehicleTypeOption?
        get() = vehicleTypes.firstOrNull { it.id == selectedVehicleTypeId }

    val workProfile: VehicleWorkProfile?
        get() = if (WorkDetailsCodec.categoryShowsVehiclePicker(selectedCategory)) {
            WorkDetailsCodec.resolveVehicleWorkProfile(selectedVehicle?.code)
        } else {
            null
        }

    val filteredVehicles: List<VehicleTypeOption>
        get() = WorkDetailsCodec.filterVehiclesForCategory(selectedCategory, vehicleTypes)

    val showVehiclePicker: Boolean
        get() = WorkDetailsCodec.categoryShowsVehiclePicker(selectedCategory)
}

@HiltViewModel
class FieldServiceFormViewModel @Inject constructor(
    private val repository: FieldServiceRepository,
    private val locationRepository: LocationRepository,
    private val adminApi: AdminApi,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        FieldServiceFormUiState(serviceDate = LocalDate.now().toString()),
    )
    val uiState: StateFlow<FieldServiceFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val districts = locationRepository.listDistricts().getOrDefault(emptyList())
            val vehicles = loadVehicleTypes()
            val crops = loadCropTypes()
            repository.listFarmers().fold(
                onSuccess = { farmers ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            districts = districts,
                            farmers = farmers,
                            vehicleTypes = vehicles,
                            cropTypes = crops,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            districts = districts,
                            vehicleTypes = vehicles,
                            cropTypes = crops,
                            errorMessage = error.message,
                        )
                    }
                },
            )
        }
    }

    fun onCategorySelected(value: String) {
        _uiState.update {
            it.copy(
                selectedCategory = value,
                selectedVehicleTypeId = null,
            )
        }
    }

    fun onServiceDateChanged(value: String) = _uiState.update { it.copy(serviceDate = value) }

    fun onFarmerSelected(id: String?) = _uiState.update { it.copy(selectedFarmerId = id) }

    fun onVehicleTypeSelected(id: String?) {
        val vehicle = _uiState.value.vehicleTypes.firstOrNull { it.id == id }
        val profile = WorkDetailsCodec.resolveVehicleWorkProfile(vehicle?.code)
        _uiState.update {
            it.copy(
                selectedVehicleTypeId = id,
                workTrips = when (profile) {
                    VehicleWorkProfile.TROLLEY,
                    VehicleWorkProfile.BOLERO,
                    VehicleWorkProfile.DCM,
                    -> if (it.workTrips.isBlank()) "1" else it.workTrips
                    else -> it.workTrips
                },
                workLocality = if (profile == VehicleWorkProfile.BOLERO && it.workLocality.isBlank()) {
                    "local"
                } else {
                    it.workLocality
                },
            )
        }
    }

    fun onWorkCropSelected(code: String?, name: String?) {
        _uiState.update { it.copy(workCropCode = code.orEmpty(), workCropName = name.orEmpty()) }
    }

    fun onWorkAreaAcresChanged(value: String) {
        if (value.isEmpty() || value.matches(DECIMAL)) {
            _uiState.update { it.copy(workAreaAcres = value) }
        }
    }

    fun onWorkCultivationStageChanged(value: String) =
        _uiState.update { it.copy(workCultivationStage = value) }

    fun onWorkTripsChanged(value: String) {
        if (value.isEmpty() || value.matches(INT)) {
            _uiState.update { it.copy(workTrips = value) }
        }
    }

    fun onWorkPurposeChanged(value: String) = _uiState.update { it.copy(workPurpose = value) }
    fun onWorkMaterialChanged(value: String) = _uiState.update { it.copy(workMaterial = value) }
    fun onWorkLocalityChanged(value: String) = _uiState.update { it.copy(workLocality = value) }

    fun onWorkDistanceKmChanged(value: String) {
        if (value.isEmpty() || value.matches(DECIMAL)) {
            _uiState.update { it.copy(workDistanceKm = value) }
        }
    }

    fun onWorkWeightKgChanged(value: String) {
        if (value.isEmpty() || value.matches(DECIMAL)) {
            _uiState.update { it.copy(workWeightKg = value) }
        }
    }

    fun onWorkGoodsTypeChanged(value: String) = _uiState.update { it.copy(workGoodsType = value) }

    fun onWorkTonnesChanged(value: String) {
        if (value.isEmpty() || value.matches(DECIMAL)) {
            _uiState.update { it.copy(workTonnes = value) }
        }
    }

    fun onWorkLoadingPointChanged(value: String) = _uiState.update { it.copy(workLoadingPoint = value) }
    fun onWorkUnloadingPointChanged(value: String) =
        _uiState.update { it.copy(workUnloadingPoint = value) }

    fun onWorkLitresChanged(value: String) {
        if (value.isEmpty() || value.matches(DECIMAL)) {
            _uiState.update { it.copy(workLitres = value) }
        }
    }

    fun onWorkSprayTypeChanged(value: String) = _uiState.update { it.copy(workSprayType = value) }

    fun onTotalAmountChanged(value: String) {
        if (value.isEmpty() || value.matches(DECIMAL)) {
            _uiState.update { it.copy(totalAmount = value) }
        }
    }

    fun onDieselAmountChanged(value: String) {
        if (value.isEmpty() || value.matches(DECIMAL)) {
            _uiState.update { it.copy(dieselAmount = value) }
        }
    }

    fun onHoursChanged(value: String) {
        if (value.isEmpty() || value.matches(DECIMAL)) {
            _uiState.update { it.copy(hours = value) }
        }
    }

    fun onCommentsChanged(value: String) = _uiState.update { it.copy(comments = value) }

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

    fun save() {
        val state = _uiState.value
        if (state.serviceDate.isBlank()) {
            _uiState.update { it.copy(validationErrors = mapOf("date" to "required")) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val location = state.selectedVillageName ?: state.selectedFarmer?.villageName
            val details = buildWorkDetails(state)
            val comments = WorkDetailsCodec.mergeIntoComments(state.comments, details)
            repository.createRecord(
                CreateFieldServiceInput(
                    serviceCategory = state.selectedCategory,
                    serviceDate = state.serviceDate,
                    farmerId = state.selectedFarmerId,
                    vehicleTypeId = state.selectedVehicleTypeId,
                    location = location,
                    hours = state.hours.ifBlank { null },
                    dieselAmount = state.dieselAmount,
                    totalAmount = state.totalAmount,
                    comments = comments,
                ),
            ).fold(
                onSuccess = { _uiState.update { it.copy(isSaving = false, saveSuccess = true) } },
                onFailure = { error ->
                    _uiState.update { it.copy(isSaving = false, errorMessage = error.message) }
                },
            )
        }
    }

    private fun buildWorkDetails(state: FieldServiceFormUiState): VehicleWorkDetails? {
        val profile = state.workProfile ?: return null
        return when (profile) {
            VehicleWorkProfile.TRACTOR -> VehicleWorkDetails(
                profile = profile.code,
                cropCode = state.workCropCode.ifBlank { null },
                cropName = state.workCropName.ifBlank { null },
                areaAcres = state.workAreaAcres.ifBlank { null },
                cultivationStage = state.workCultivationStage.ifBlank { null },
            )
            VehicleWorkProfile.TROLLEY -> VehicleWorkDetails(
                profile = profile.code,
                trips = state.workTrips.ifBlank { null },
                purpose = state.workPurpose.ifBlank { null },
                material = state.workMaterial.ifBlank { null },
            )
            VehicleWorkProfile.BOLERO -> VehicleWorkDetails(
                profile = profile.code,
                trips = state.workTrips.ifBlank { null },
                locality = state.workLocality.ifBlank { null },
                distanceKm = state.workDistanceKm.ifBlank { null },
                weightKg = state.workWeightKg.ifBlank { null },
                goodsType = state.workGoodsType.ifBlank { null },
            )
            VehicleWorkProfile.DCM -> VehicleWorkDetails(
                profile = profile.code,
                trips = state.workTrips.ifBlank { null },
                distanceKm = state.workDistanceKm.ifBlank { null },
                tonnes = state.workTonnes.ifBlank { null },
                loadingPoint = state.workLoadingPoint.ifBlank { null },
                unloadingPoint = state.workUnloadingPoint.ifBlank { null },
            )
            VehicleWorkProfile.PUMP -> VehicleWorkDetails(
                profile = profile.code,
                cropCode = state.workCropCode.ifBlank { null },
                cropName = state.workCropName.ifBlank { null },
                areaAcres = state.workAreaAcres.ifBlank { null },
                litres = state.workLitres.ifBlank { null },
            )
            VehicleWorkProfile.DRONE -> VehicleWorkDetails(
                profile = profile.code,
                cropCode = state.workCropCode.ifBlank { null },
                cropName = state.workCropName.ifBlank { null },
                areaAcres = state.workAreaAcres.ifBlank { null },
                sprayType = state.workSprayType.ifBlank { null },
            )
        }
    }

    private suspend fun loadVehicleTypes(): List<VehicleTypeOption> =
        when (val result = safeApiCall { adminApi.listVehicleTypes(pageSize = 100) }) {
            is NetworkResult.Success ->
                result.data.data.items.map {
                    VehicleTypeOption(
                        id = it.id,
                        name = com.krishifarms.mobile.core.locale.LocalizedNames.pick(it.name, it.nameTe),
                        code = it.code,
                        isActive = it.isActive,
                    )
                }
            is NetworkResult.Error -> emptyList()
        }

    private suspend fun loadCropTypes(): List<CropTypeOption> =
        when (val result = safeApiCall { adminApi.listCropTypes(pageSize = 100) }) {
            is NetworkResult.Success ->
                result.data.data.items
                    .filter { it.isActive }
                    .map {
                        CropTypeOption(
                            id = it.id,
                            name = com.krishifarms.mobile.core.locale.LocalizedNames.pick(it.name, it.nameTe),
                            code = it.code,
                        )
                    }
            is NetworkResult.Error -> emptyList()
        }

    companion object {
        private val DECIMAL = Regex("^\\d*\\.?\\d*$")
        private val INT = Regex("^\\d*$")
    }
}
