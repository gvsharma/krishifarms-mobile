package com.krishifarms.mobile.feature.procurement.presentation.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.krishifarms.mobile.R
import com.krishifarms.mobile.core.ui.components.KfPrimaryButton
import com.krishifarms.mobile.core.ui.components.KfTextField
import com.krishifarms.mobile.core.ui.components.LocationCascade
import com.krishifarms.mobile.feature.procurement.domain.ProcurementDraftExtrasCodec

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcurementFormScreen(
    onBack: () -> Unit,
    onSaved: (String) -> Unit,
    viewModel: ProcurementFormViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var farmerExpanded by remember { mutableStateOf(false) }
    var cropExpanded by remember { mutableStateOf(false) }
    var buyerExpanded by remember { mutableStateOf(false) }
    var termsExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.saveSuccess, uiState.savedProcurementId) {
        if (uiState.saveSuccess && uiState.savedProcurementId != null) {
            onSaved(uiState.savedProcurementId!!)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.procurement_create_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                },
            )
        },
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.procurement_wizard_step_basic),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )

                ExposedDropdownMenuBox(
                    expanded = farmerExpanded,
                    onExpandedChange = { farmerExpanded = !farmerExpanded },
                ) {
                    OutlinedTextField(
                        value = uiState.selectedFarmer?.let { "${it.name} (${it.village})" } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.procurement_field_farmer)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = farmerExpanded) },
                        isError = uiState.validationErrors.containsKey("farmer"),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                    )
                    ExposedDropdownMenu(
                        expanded = farmerExpanded,
                        onDismissRequest = { farmerExpanded = false },
                    ) {
                        uiState.farmers.forEach { farmer ->
                            DropdownMenuItem(
                                text = { Text("${farmer.name} (${farmer.village})") },
                                onClick = {
                                    viewModel.onFarmerSelected(farmer.id)
                                    farmerExpanded = false
                                },
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.procurement_location_optional),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LocationCascade(
                    districts = uiState.districts,
                    mandals = uiState.mandals,
                    villages = uiState.villages,
                    selectedDistrictId = uiState.selectedDistrictId,
                    selectedMandalId = uiState.selectedMandalId,
                    selectedVillageId = uiState.selectedVillageId,
                    onDistrictSelected = viewModel::onDistrictSelected,
                    onMandalSelected = viewModel::onMandalSelected,
                    onVillageSelected = viewModel::onVillageSelected,
                    loading = uiState.locationLoading,
                )

                ExposedDropdownMenuBox(
                    expanded = cropExpanded,
                    onExpandedChange = { cropExpanded = !cropExpanded },
                ) {
                    OutlinedTextField(
                        value = uiState.selectedCrop?.name ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.procurement_field_crop)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cropExpanded) },
                        isError = uiState.validationErrors.containsKey("crop"),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                    )
                    ExposedDropdownMenu(
                        expanded = cropExpanded,
                        onDismissRequest = { cropExpanded = false },
                    ) {
                        uiState.cropOptions.forEach { crop ->
                            DropdownMenuItem(
                                text = { Text(crop.name) },
                                onClick = {
                                    viewModel.onCropSelected(crop.id)
                                    cropExpanded = false
                                },
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = buyerExpanded,
                    onExpandedChange = { buyerExpanded = !buyerExpanded },
                ) {
                    OutlinedTextField(
                        value = uiState.selectedBuyer?.name ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.procurement_field_buyer)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = buyerExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                    )
                    ExposedDropdownMenu(
                        expanded = buyerExpanded,
                        onDismissRequest = { buyerExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.procurement_buyer_none)) },
                            onClick = {
                                viewModel.onBuyerSelected(null)
                                buyerExpanded = false
                            },
                        )
                        uiState.buyers.forEach { buyer ->
                            DropdownMenuItem(
                                text = { Text(buyer.name) },
                                onClick = {
                                    viewModel.onBuyerSelected(buyer.id)
                                    buyerExpanded = false
                                },
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = termsExpanded,
                    onExpandedChange = { termsExpanded = !termsExpanded },
                ) {
                    OutlinedTextField(
                        value = ProcurementDraftExtrasCodec.PAYMENT_TERM_OPTIONS
                            .firstOrNull { it.first == uiState.paymentTerms }
                            ?.second
                            .orEmpty(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.procurement_field_payment_terms)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = termsExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                    )
                    ExposedDropdownMenu(
                        expanded = termsExpanded,
                        onDismissRequest = { termsExpanded = false },
                    ) {
                        ProcurementDraftExtrasCodec.PAYMENT_TERM_OPTIONS.forEach { (value, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    viewModel.onPaymentTermsChanged(value)
                                    termsExpanded = false
                                },
                            )
                        }
                    }
                }

                if (uiState.paymentTerms == "custom") {
                    KfTextField(
                        value = uiState.paymentTermsCustom,
                        onValueChange = viewModel::onPaymentTermsCustomChanged,
                        label = stringResource(R.string.procurement_field_payment_terms_custom),
                    )
                }

                KfTextField(
                    value = uiState.bags,
                    onValueChange = viewModel::onBagsChanged,
                    label = stringResource(R.string.procurement_field_bags),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = uiState.validationErrors.containsKey("bags"),
                )
                KfTextField(
                    value = uiState.weight,
                    onValueChange = viewModel::onWeightChanged,
                    label = stringResource(R.string.procurement_field_weight),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = uiState.validationErrors.containsKey("weight"),
                )
                KfTextField(
                    value = uiState.moisture,
                    onValueChange = viewModel::onMoistureChanged,
                    label = stringResource(R.string.procurement_field_moisture),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                KfTextField(
                    value = uiState.rate,
                    onValueChange = viewModel::onRateChanged,
                    label = stringResource(R.string.procurement_field_rate),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )

                uiState.errorMessage?.let { message ->
                    Text(message, color = MaterialTheme.colorScheme.error)
                }
                if (uiState.validationErrors.containsKey("village")) {
                    Text(
                        stringResource(R.string.procurement_village_required),
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                KfPrimaryButton(
                    onClick = viewModel::save,
                    enabled = !uiState.isSaving,
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp))
                    }
                    Text(stringResource(R.string.procurement_save_draft))
                }
            }
        }
    }
}
