package com.krishifarms.mobile.feature.procurement.presentation.detail

import com.krishifarms.mobile.feature.procurement.domain.model.Procurement

data class ProcurementDetailUiState(
    val isLoading: Boolean = true,
    val procurement: Procurement? = null,
    val isWorking: Boolean = false,
    val cancelDialogOpen: Boolean = false,
    val reverseDialogOpen: Boolean = false,
    val cancelReason: String = "",
    val reverseReason: String = "",
    val canCancel: Boolean = false,
    val canReverse: Boolean = false,
    val canWeigh: Boolean = false,
    val errorMessage: String? = null,
    val actionMessage: String? = null,
)
