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
    permissionManager: PermissionManager,
) : ViewModel() {

    private val procurementId: String = checkNotNull(savedStateHandle[ProcurementRoutes.ARG_PROCUREMENT_ID])

    private val _uiState = MutableStateFlow(
        ProcurementDetailUiState(
            canCancel = permissionManager.has(Permission.PROCUREMENT_DELETE),
            canReverse = permissionManager.has(Permission.PROCUREMENT_APPROVE) &&
                permissionManager.userContext.value?.roles?.contains("OWNER") == true,
            canWeigh = permissionManager.has(Permission.PROCUREMENT_UPDATE),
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
                            errorMessage = if (procurement == null) "Procurement not found" else null,
                        )
                    }
                }
        }
    }

    fun openCancelDialog() = _uiState.update {
        it.copy(cancelDialogOpen = true, cancelReason = "", actionMessage = null)
    }
    fun closeCancelDialog() = _uiState.update { it.copy(cancelDialogOpen = false) }
    fun openReverseDialog() = _uiState.update {
        it.copy(reverseDialogOpen = true, reverseReason = "", actionMessage = null)
    }
    fun closeReverseDialog() = _uiState.update { it.copy(reverseDialogOpen = false) }
    fun onCancelReasonChange(value: String) = _uiState.update { it.copy(cancelReason = value) }
    fun onReverseReasonChange(value: String) = _uiState.update { it.copy(reverseReason = value) }

    fun submit() = runAction { repository.submitProcurement(procurementId) }
    fun applyPrice() = runAction { repository.applyPrice(procurementId) }
    fun confirm() = runAction { repository.confirmProcurement(procurementId) }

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
