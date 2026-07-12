package com.krishifarms.mobile.feature.admin.presentation.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.krishifarms.mobile.R
import com.krishifarms.mobile.feature.admin.domain.AdminCatalogType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogFormScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: CatalogFormViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val catalogType = uiState.catalogType
    val isEdit = uiState.itemId != null

    LaunchedEffect(uiState.saved) {
        if (uiState.saved) onSaved()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEdit) R.string.admin_edit_item else R.string.admin_add_item,
                        ),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = uiState.name,
                onValueChange = viewModel::onNameChange,
                label = { Text(stringResource(R.string.admin_field_name)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            if (catalogType != AdminCatalogType.BUYERS && catalogType != AdminCatalogType.AGENTS && catalogType != AdminCatalogType.EXPENSE_CATEGORIES) {
                OutlinedTextField(
                    value = uiState.code,
                    onValueChange = viewModel::onCodeChange,
                    label = { Text(stringResource(R.string.admin_field_code)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isEdit || catalogType == AdminCatalogType.PAYMENT_MODES,
                )
            }

            if (catalogType == AdminCatalogType.BUYERS || catalogType == AdminCatalogType.AGENTS) {
                OutlinedTextField(
                    value = uiState.phone,
                    onValueChange = viewModel::onPhoneChange,
                    label = { Text(stringResource(R.string.admin_field_phone)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }

            if (catalogType == AdminCatalogType.ACTIVITY_TYPES || catalogType == AdminCatalogType.EXPENSE_CATEGORIES) {
                OutlinedTextField(
                    value = uiState.category,
                    onValueChange = viewModel::onCategoryChange,
                    label = {
                        Text(
                            stringResource(
                                if (catalogType == AdminCatalogType.ACTIVITY_TYPES) {
                                    R.string.admin_field_service_category
                                } else {
                                    R.string.admin_field_type
                                },
                            ),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }

            uiState.errorMessage?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }

            Button(
                onClick = viewModel::save,
                enabled = !uiState.isSaving && uiState.name.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.common_save))
                }
            }
        }
    }
}
