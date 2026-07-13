package com.krishifarms.mobile.feature.fieldservices.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishifarms.mobile.R
import com.krishifarms.mobile.core.security.rbac.Permission
import com.krishifarms.mobile.core.security.rbac.PermissionManager
import com.krishifarms.mobile.feature.fieldservices.domain.model.FieldServiceCategories
import com.krishifarms.mobile.feature.fieldservices.domain.model.FieldServiceRecord
import com.krishifarms.mobile.feature.fieldservices.domain.repository.FieldServiceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FieldServiceListUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val items: List<FieldServiceRecord> = emptyList(),
    val categoryFilter: String = "",
    val categoryChips: List<Pair<String, Int>> =
        listOf("" to R.string.field_service_filter_all) + FieldServiceCategories.ALL,
    val errorMessage: String? = null,
    val canCreate: Boolean = false,
)

@HiltViewModel
class FieldServiceListViewModel @Inject constructor(
    private val repository: FieldServiceRepository,
    permissionManager: PermissionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        FieldServiceListUiState(canCreate = permissionManager.has(Permission.FIELD_SERVICE_CREATE)),
    )
    val uiState: StateFlow<FieldServiceListUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(categoryFilter = category) }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val refreshing = _uiState.value.items.isNotEmpty()
            _uiState.update {
                it.copy(
                    isLoading = !refreshing,
                    isRefreshing = refreshing,
                    errorMessage = null,
                )
            }
            repository.listRecords(_uiState.value.categoryFilter.ifBlank { null }).fold(
                onSuccess = { items ->
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, items = items)
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = error.message,
                        )
                    }
                },
            )
        }
    }
}
