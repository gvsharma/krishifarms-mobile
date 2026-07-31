package com.krishifarms.mobile.feature.procurement.presentation.weighment

import com.krishifarms.mobile.feature.procurement.domain.ProcurementWeighmentCalculator
import com.krishifarms.mobile.feature.procurement.domain.WeighmentTotals
import com.krishifarms.mobile.feature.procurement.domain.model.Procurement

data class BagWeighmentEntry(
    val id: String,
    val weight: String = "",
)

data class ProcurementWeighmentUiState(
    val isLoading: Boolean = true,
    val procurement: Procurement? = null,
    val bags: List<BagWeighmentEntry> = emptyList(),
    val tareWeight: String = "0",
    val moisture: String = "",
    val canUpdate: Boolean = false,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null,
    val validationErrors: Map<String, String> = emptyMap(),
) {
    val totals: WeighmentTotals?
        get() {
            val weights = ProcurementWeighmentCalculator.parseBagWeights(bags.map { it.weight }) ?: return null
            val tare = tareWeight.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            return ProcurementWeighmentCalculator.totals(weights, tare)
        }
}
