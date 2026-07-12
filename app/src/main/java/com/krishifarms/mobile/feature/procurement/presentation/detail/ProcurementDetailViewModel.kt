package com.krishifarms.mobile.feature.procurement.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishifarms.mobile.core.navigation.ProcurementRoutes
import com.krishifarms.mobile.core.security.rbac.Permission
import com.krishifarms.mobile.core.security.rbac.PermissionManager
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
class ProcurementDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ProcurementRepository,
    private val permissionManager: PermissionManager,
) : ViewModel() {

    private val procurementId: String = checkNotNull(savedStateHandle[ProcurementRoutes.ARG_PROCUREMENT_ID])

    private val _uiState = MutableStateFlow(
        ProcurementDetailUiState(
            canCancel = permissionManager.has(Permission.PROCUREMENT_DELETE),
            canReverse = permissionManager.has(Permission.PROCUREMENT_APPROVE) &&
                permissionManager.userContext.value?.roles?.contains("OWNER") == true,
        ),
    )
    val uiState: StateFlow<ProcurementDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeProcurement(procurementId)
                .catch { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message)
                    }
                }
                .collect { procurement ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            procurement = procurement,
                            bagCount = if (it.bagCount.isBlank() && procurement != null) {
                                procurement.bags.toString()
                            } else {
                                it.bagCount
                            },
                            moisture = if (it.moisture.isBlank() && procurement != null && procurement.moisture > 0) {
                                procurement.moisture.toString()
                            } else {
                                it.moisture
                            },
                            errorMessage = if (procurement == null) "Procurement not found" else null,
                        )
                    }
                }
        }
    }

    fun openWeighDialog() = _uiState.update { it.copy(weighDialogOpen = true, actionMessage = null) }
    fun closeWeighDialog() = _uiState.update { it.copy(weighDialogOpen = false) }
    fun openCancelDialog() = _uiState.update {
        it.copy(cancelDialogOpen = true, cancelReason = "", actionMessage = null)
    }
    fun closeCancelDialog() = _uiState.update { it.copy(cancelDialogOpen = false) }
    fun openReverseDialog() = _uiState.update {
        it.copy(reverseDialogOpen = true, reverseReason = "", actionMessage = null)
    }
    fun closeReverseDialog() = _uiState.update { it.copy(reverseDialogOpen = false) }
    fun onGrossChange(value: String) = _uiState.update { it.copy(grossWeight = value) }
    fun onTareChange(value: String) = _uiState.update { it.copy(tareWeight = value) }
    fun onMoistureChange(value: String) = _uiState.update { it.copy(moisture = value) }
    fun onBagCountChange(value: String) = _uiState.update { it.copy(bagCount = value) }
    fun onCancelReasonChange(value: String) = _uiState.update { it.copy(cancelReason = value) }
    fun onReverseReasonChange(value: String) = _uiState.update { it.copy(reverseReason = value) }

    fun submit() = runAction { repository.submitProcurement(procurementId) }
    fun applyPrice() = runAction { repository.applyPrice(procurementId) }
    fun confirm() = runAction { repository.confirmProcurement(procurementId) }

    fun submitWeighment() {
        val state = _uiState.value
        val gross = state.grossWeight.toDoubleOrNull()
        if (gross == null || gross <= 0) {
            _uiState.update { it.copy(actionMessage = "Enter gross weight") }
            return
        }
        runAction {
            repository.recordWeighment(
                id = procurementId,
                grossWeightKg = gross,
                tareWeightKg = state.tareWeight.toDoubleOrNull() ?: 0.0,
                moisturePct = state.moisture.toDoubleOrNull(),
                bagCount = state.bagCount.toIntOrNull(),
            )
        }
        _uiState.update { it.copy(weighDialogOpen = false) }
    }

    fun submitCancel() {
        val reason = _uiState.value.cancelReason.trim()
        if (reason.length < 3) {
            _uiState.update { it.copy(actionMessage = "Reason must be at least 3 characters") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, actionMessage = null) }
            repository.cancelProcurement(procurementId, reason).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(isWorking = false, cancelDialogOpen = false, cancelReason = "")
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isWorking = false, actionMessage = error.message ?: "Cancel failed")
                    }
                },
            )
        }
    }

    fun submitReverse() {
        val reason = _uiState.value.reverseReason.trim()
        if (reason.length < 3) {
            _uiState.update { it.copy(actionMessage = "Reason must be at least 3 characters") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, actionMessage = null) }
            repository.reverseProcurement(procurementId, reason).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(isWorking = false, reverseDialogOpen = false, reverseReason = "")
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isWorking = false, actionMessage = error.message ?: "Reverse failed")
                    }
                },
            )
        }
    }

    private fun runAction(block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, actionMessage = null, errorMessage = null) }
            block().fold(
                onSuccess = {
                    _uiState.update { it.copy(isWorking = false, actionMessage = null) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isWorking = false, actionMessage = error.message ?: "Action failed")
                    }
                },
            )
        }
    }

    companion object {
        val CANCELLABLE_STATUSES = setOf("draft", "pending_weighment", "weighed")
    }
}
