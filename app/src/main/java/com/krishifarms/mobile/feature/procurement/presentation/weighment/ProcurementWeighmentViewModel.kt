package com.krishifarms.mobile.feature.procurement.presentation.weighment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishifarms.mobile.core.common.IdGenerator
import com.krishifarms.mobile.core.navigation.ProcurementRoutes
import com.krishifarms.mobile.core.security.rbac.Permission
import com.krishifarms.mobile.core.security.rbac.PermissionManager
import com.krishifarms.mobile.feature.procurement.domain.ProcurementWeighmentCalculator
import com.krishifarms.mobile.feature.procurement.domain.repository.ProcurementRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProcurementWeighmentViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ProcurementRepository,
    permissionManager: PermissionManager,
) : ViewModel() {

    private val procurementId: String = checkNotNull(savedStateHandle[ProcurementRoutes.ARG_PROCUREMENT_ID])

    private val _uiState = MutableStateFlow(
        ProcurementWeighmentUiState(
            canUpdate = permissionManager.has(Permission.PROCUREMENT_UPDATE),
        ),
    )
    val uiState: StateFlow<ProcurementWeighmentUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeProcurement(procurementId)
                .catch { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message)
                    }
                }
                .collect { procurement ->
                    _uiState.update { state ->
                        val nextBags = when {
                            state.bags.isNotEmpty() -> state.bags
                            procurement != null && procurement.bags > 0 ->
                                List(procurement.bags) { index ->
                                    BagWeighmentEntry(id = "bag-$index")
                                }
                            else -> listOf(BagWeighmentEntry(id = IdGenerator.newLocalId()))
                        }
                        state.copy(
                            isLoading = false,
                            procurement = procurement,
                            bags = nextBags,
                            moisture = if (state.moisture.isBlank() && procurement != null && procurement.moisture > 0) {
                                procurement.moisture.toString()
                            } else {
                                state.moisture
                            },
                            errorMessage = when {
                                procurement == null -> "Procurement not found"
                                procurement.status != "pending_weighment" -> "Weighment is only available for pending tickets"
                                procurement.serverId == null -> "Sync this procurement before recording weighment"
                                !state.canUpdate -> "You do not have permission to record weighment"
                                else -> null
                            },
                        )
                    }
                }
        }
    }

    fun onBagWeightChanged(bagId: String, value: String) {
        if (!isValidDecimal(value)) return
        _uiState.update { state ->
            state.copy(
                bags = state.bags.map { bag ->
                    if (bag.id == bagId) bag.copy(weight = value) else bag
                },
                validationErrors = state.validationErrors - "bags",
            )
        }
    }

    fun addBag() {
        _uiState.update { state ->
            state.copy(
                bags = state.bags + BagWeighmentEntry(id = IdGenerator.newLocalId()),
            )
        }
    }

    fun removeBag(bagId: String) {
        _uiState.update { state ->
            if (state.bags.size <= 1) return@update state
            state.copy(
                bags = state.bags.filterNot { it.id == bagId },
                validationErrors = state.validationErrors - "bags",
            )
        }
    }

    fun onTareChanged(value: String) {
        if (isValidDecimal(value)) {
            _uiState.update { it.copy(tareWeight = value) }
        }
    }

    fun onMoistureChanged(value: String) {
        if (isValidDecimal(value)) {
            _uiState.update { it.copy(moisture = value) }
        }
    }

    fun submit() {
        val state = _uiState.value
        if (!state.canUpdate) {
            _uiState.update { it.copy(errorMessage = "You do not have permission to record weighment") }
            return
        }

        val weights = ProcurementWeighmentCalculator.parseBagWeights(state.bags.map { it.weight })
        if (weights == null || weights.isEmpty()) {
            _uiState.update { it.copy(validationErrors = mapOf("bags" to "required")) }
            return
        }

        val totals = state.totals ?: run {
            _uiState.update { it.copy(validationErrors = mapOf("bags" to "required")) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, validationErrors = emptyMap()) }
            repository.recordWeighment(
                id = procurementId,
                grossWeightKg = totals.grossWeightKg,
                tareWeightKg = totals.tareWeightKg,
                moisturePct = state.moisture.toDoubleOrNull(),
                bagCount = totals.bagCount,
            ).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = error.message ?: "Weighment failed")
                    }
                },
            )
        }
    }

    private fun isValidDecimal(value: String): Boolean {
        if (value.isEmpty()) return true
        return value.matches(Regex("^\\d*(\\.\\d{0,2})?$"))
    }
}
