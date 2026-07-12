package com.krishifarms.mobile.feature.procurement.presentation.form

import com.krishifarms.mobile.core.ui.components.LocationOption
import com.krishifarms.mobile.feature.procurement.domain.model.BuyerOption
import com.krishifarms.mobile.feature.procurement.domain.model.CropTypeOption
import com.krishifarms.mobile.feature.procurement.domain.model.FarmerOption

data class ProcurementFormUiState(
    val isLoading: Boolean = true,
    val farmers: List<FarmerOption> = emptyList(),
    val cropOptions: List<CropTypeOption> = emptyList(),
    val buyers: List<BuyerOption> = emptyList(),
    val districts: List<LocationOption> = emptyList(),
    val mandals: List<LocationOption> = emptyList(),
    val villages: List<LocationOption> = emptyList(),
    val selectedFarmerId: String? = null,
    val selectedCropTypeId: String? = null,
    val selectedBuyerId: String? = null,
    val selectedDistrictId: String? = null,
    val selectedMandalId: String? = null,
    val selectedVillageId: String? = null,
    val locationLoading: Boolean = false,
    val bags: String = "",
    val weight: String = "",
    val moisture: String = "",
    val rate: String = "",
    val paymentTerms: String = "",
    val paymentTermsCustom: String = "",
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val savedProcurementId: String? = null,
    val errorMessage: String? = null,
    val validationErrors: Map<String, String> = emptyMap(),
) {
    val selectedFarmer: FarmerOption?
        get() = farmers.find { it.id == selectedFarmerId }

    val selectedCrop: CropTypeOption?
        get() = cropOptions.find { it.id == selectedCropTypeId }

    val selectedBuyer: BuyerOption?
        get() = buyers.find { it.id == selectedBuyerId }

    val effectiveVillageId: String?
        get() = selectedVillageId?.takeIf { it.isNotBlank() } ?: selectedFarmer?.villageId

    val effectiveVillageName: String
        get() = villages.firstOrNull { it.id == selectedVillageId }?.name
            ?: selectedFarmer?.village.orEmpty()
}
