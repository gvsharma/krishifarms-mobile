package com.krishifarms.mobile.feature.comments.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishifarms.mobile.core.common.Result
import com.krishifarms.mobile.core.security.rbac.Permission
import com.krishifarms.mobile.core.security.rbac.PermissionManager
import com.krishifarms.mobile.feature.comments.domain.model.Comment
import com.krishifarms.mobile.feature.comments.domain.repository.CommentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CommentThreadUiState(
    val comments: List<Comment> = emptyList(),
    val draft: String = "",
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val canView: Boolean = false,
    val canCreate: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class CommentViewModel @Inject constructor(
    private val repository: CommentRepository,
    permissionManager: PermissionManager,
) : ViewModel() {

    private val canView = permissionManager.has(Permission.COMMENT_VIEW)
    private val canCreate = permissionManager.has(Permission.COMMENT_CREATE)

    private val _uiState = MutableStateFlow(
        CommentThreadUiState(canView = canView, canCreate = canCreate, isLoading = canView),
    )
    val uiState: StateFlow<CommentThreadUiState> = _uiState.asStateFlow()

    private var boundEntityType: String? = null
    private var boundEntityId: String? = null

    fun bind(entityType: String, entityId: String) {
        if (boundEntityType == entityType && boundEntityId == entityId) return
        boundEntityType = entityType
        boundEntityId = entityId
        if (!canView) {
            _uiState.update { it.copy(isLoading = false) }
            return
        }
        refresh()
    }

    fun onDraftChanged(value: String) {
        _uiState.update { it.copy(draft = value, errorMessage = null) }
    }

    fun submitComment() {
        val entityType = boundEntityType ?: return
        val entityId = boundEntityId ?: return
        val body = _uiState.value.draft.trim()
        if (!canCreate || body.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = repository.createComment(entityType, entityId, body)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            comments = it.comments + result.data,
                            draft = "",
                            isSubmitting = false,
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = result.message)
                    }
                }
                is Result.Loading -> Unit
            }
        }
    }

    fun refresh() {
        val entityType = boundEntityType ?: return
        val entityId = boundEntityId ?: return
        if (!canView) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.listComments(entityType, entityId)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, comments = result.data)
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
                is Result.Loading -> Unit
            }
        }
    }
}
