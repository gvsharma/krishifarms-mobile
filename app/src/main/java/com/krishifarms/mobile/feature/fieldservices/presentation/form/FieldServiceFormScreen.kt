package com.krishifarms.mobile.feature.fieldservices.presentation.form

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
import com.krishifarms.mobile.feature.fieldservices.domain.VehicleWorkProfile
import com.krishifarms.mobile.feature.fieldservices.domain.WorkDetailsCodec

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldServiceFormScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: FieldServiceFormViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var categoryExpanded by remember { mutableStateOf(false) }
    var farmerExpanded by remember { mutableStateOf(false) }
    var vehicleExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) onSaved()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.field_service_form_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                        )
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
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded },
                ) {
                    OutlinedTextField(
                        value = stringResource(
                            uiState.categories.firstOrNull { it.first == uiState.selectedCategory }?.second
                                ?: R.string.field_service_cat_tractor_work,
                        ),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.field_service_category)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                    ) {
                        uiState.categories.forEach { (value, labelRes) ->
                            DropdownMenuItem(
                                text = { Text(stringResource(labelRes)) },
                                onClick = {
                                    viewModel.onCategorySelected(value)
                                    categoryExpanded = false
                                },
                            )
                        }
                    }
                }

                KfTextField(
                    value = uiState.serviceDate,
                    onValueChange = viewModel::onServiceDateChanged,
                    label = stringResource(R.string.field_service_date),
                    isError = uiState.validationErrors.containsKey("date"),
                )

                ExposedDropdownMenuBox(
                    expanded = farmerExpanded,
                    onExpandedChange = { farmerExpanded = !farmerExpanded },
                ) {
                    OutlinedTextField(
                        value = uiState.selectedFarmer?.let {
                            "${it.fullName}${it.villageName?.let { v -> " ($v)" } ?: ""}"
                        }.orEmpty(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.field_service_farmer_optional)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = farmerExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                    )
                    ExposedDropdownMenu(
                        expanded = farmerExpanded,
                        onDismissRequest = { farmerExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.common_none)) },
                            onClick = {
                                viewModel.onFarmerSelected(null)
                                farmerExpanded = false
                            },
                        )
                        uiState.farmers.forEach { farmer ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "${farmer.fullName}${farmer.villageName?.let { " ($it)" } ?: ""}",
                                    )
                                },
                                onClick = {
                                    viewModel.onFarmerSelected(farmer.id)
                                    farmerExpanded = false
                                },
                            )
                        }
                    }
                }

                if (uiState.showVehiclePicker) {
                    ExposedDropdownMenuBox(
                        expanded = vehicleExpanded,
                        onExpandedChange = { vehicleExpanded = !vehicleExpanded },
                    ) {
                        OutlinedTextField(
                            value = uiState.selectedVehicle?.name.orEmpty(),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.field_service_vehicle_type)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = vehicleExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                        )
                        ExposedDropdownMenu(
                            expanded = vehicleExpanded,
                            onDismissRequest = { vehicleExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.common_none)) },
                                onClick = {
                                    viewModel.onVehicleTypeSelected(null)
                                    vehicleExpanded = false
                                },
                            )
                            uiState.filteredVehicles.forEach { vehicle ->
                                DropdownMenuItem(
                                    text = { Text(vehicle.name) },
                                    onClick = {
                                        viewModel.onVehicleTypeSelected(vehicle.id)
                                        vehicleExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }

                uiState.workProfile?.let { profile ->
                    Text(
                        text = workProfileTitle(profile),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    WorkDetailsFields(profile = profile, uiState = uiState, viewModel = viewModel)
                }

                Text(
                    text = stringResource(R.string.field_service_location),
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

                KfTextField(
                    value = uiState.hours,
                    onValueChange = viewModel::onHoursChanged,
                    label = stringResource(R.string.field_service_hours),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                KfTextField(
                    value = uiState.totalAmount,
                    onValueChange = viewModel::onTotalAmountChanged,
                    label = stringResource(R.string.field_service_total),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                KfTextField(
                    value = uiState.dieselAmount,
                    onValueChange = viewModel::onDieselAmountChanged,
                    label = stringResource(R.string.field_service_diesel),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                KfTextField(
                    value = uiState.comments,
                    onValueChange = viewModel::onCommentsChanged,
                    label = stringResource(R.string.field_service_comments),
                    singleLine = false,
                )

                uiState.errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                KfPrimaryButton(
                    text = if (uiState.isSaving) {
                        stringResource(R.string.common_saving)
                    } else {
                        stringResource(R.string.field_service_save)
                    },
                    onClick = viewModel::save,
                    enabled = !uiState.isSaving,
                )
            }
        }
    }
}

@Composable
private fun workProfileTitle(profile: VehicleWorkProfile): String = when (profile) {
    VehicleWorkProfile.TRACTOR -> stringResource(R.string.field_service_work_tractor)
    VehicleWorkProfile.TROLLEY -> stringResource(R.string.field_service_work_trolley)
    VehicleWorkProfile.BOLERO -> stringResource(R.string.field_service_work_bolero)
    VehicleWorkProfile.DCM -> stringResource(R.string.field_service_work_dcm)
    VehicleWorkProfile.PUMP -> stringResource(R.string.field_service_work_pump)
    VehicleWorkProfile.DRONE -> stringResource(R.string.field_service_work_drone)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkDetailsFields(
    profile: VehicleWorkProfile,
    uiState: FieldServiceFormUiState,
    viewModel: FieldServiceFormViewModel,
) {
    when (profile) {
        VehicleWorkProfile.TRACTOR -> {
            OptionDropdown(
                label = stringResource(R.string.field_service_work_crop),
                options = uiState.cropTypes.map { it.code to it.name },
                selectedValue = uiState.workCropCode,
                onSelected = { code ->
                    val crop = uiState.cropTypes.firstOrNull { it.code == code }
                    viewModel.onWorkCropSelected(crop?.code, crop?.name)
                },
                allowEmpty = true,
            )
            KfTextField(
                value = uiState.workAreaAcres,
                onValueChange = viewModel::onWorkAreaAcresChanged,
                label = stringResource(R.string.field_service_work_area),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            OptionDropdown(
                label = stringResource(R.string.field_service_work_stage),
                options = WorkDetailsCodec.CULTIVATION_STAGE_OPTIONS,
                selectedValue = uiState.workCultivationStage,
                onSelected = viewModel::onWorkCultivationStageChanged,
                allowEmpty = true,
            )
        }
        VehicleWorkProfile.TROLLEY -> {
            KfTextField(
                value = uiState.workTrips,
                onValueChange = viewModel::onWorkTripsChanged,
                label = stringResource(R.string.field_service_work_trips),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            OptionDropdown(
                label = stringResource(R.string.field_service_work_purpose),
                options = WorkDetailsCodec.TROLLEY_PURPOSE_OPTIONS,
                selectedValue = uiState.workPurpose,
                onSelected = viewModel::onWorkPurposeChanged,
                allowEmpty = true,
            )
            OptionDropdown(
                label = stringResource(R.string.field_service_work_material),
                options = WorkDetailsCodec.TROLLEY_MATERIAL_OPTIONS,
                selectedValue = uiState.workMaterial,
                onSelected = viewModel::onWorkMaterialChanged,
                allowEmpty = true,
            )
        }
        VehicleWorkProfile.BOLERO -> {
            KfTextField(
                value = uiState.workTrips,
                onValueChange = viewModel::onWorkTripsChanged,
                label = stringResource(R.string.field_service_work_trips),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            OptionDropdown(
                label = stringResource(R.string.field_service_work_locality),
                options = WorkDetailsCodec.LOCALITY_OPTIONS,
                selectedValue = uiState.workLocality,
                onSelected = viewModel::onWorkLocalityChanged,
                allowEmpty = false,
            )
            KfTextField(
                value = uiState.workDistanceKm,
                onValueChange = viewModel::onWorkDistanceKmChanged,
                label = stringResource(R.string.field_service_work_distance),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            KfTextField(
                value = uiState.workWeightKg,
                onValueChange = viewModel::onWorkWeightKgChanged,
                label = stringResource(R.string.field_service_work_weight),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            OptionDropdown(
                label = stringResource(R.string.field_service_work_goods),
                options = WorkDetailsCodec.GOODS_TYPE_OPTIONS,
                selectedValue = uiState.workGoodsType,
                onSelected = viewModel::onWorkGoodsTypeChanged,
                allowEmpty = true,
            )
        }
        VehicleWorkProfile.DCM -> {
            KfTextField(
                value = uiState.workTrips,
                onValueChange = viewModel::onWorkTripsChanged,
                label = stringResource(R.string.field_service_work_trips),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            KfTextField(
                value = uiState.workDistanceKm,
                onValueChange = viewModel::onWorkDistanceKmChanged,
                label = stringResource(R.string.field_service_work_distance),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            KfTextField(
                value = uiState.workTonnes,
                onValueChange = viewModel::onWorkTonnesChanged,
                label = stringResource(R.string.field_service_work_tonnes),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            if (uiState.villages.isNotEmpty()) {
                OptionDropdown(
                    label = stringResource(R.string.field_service_work_loading),
                    options = uiState.villages.map { it.name to it.name },
                    selectedValue = uiState.workLoadingPoint,
                    onSelected = viewModel::onWorkLoadingPointChanged,
                    allowEmpty = true,
                )
                OptionDropdown(
                    label = stringResource(R.string.field_service_work_unloading),
                    options = uiState.villages.map { it.name to it.name },
                    selectedValue = uiState.workUnloadingPoint,
                    onSelected = viewModel::onWorkUnloadingPointChanged,
                    allowEmpty = true,
                )
            } else {
                KfTextField(
                    value = uiState.workLoadingPoint,
                    onValueChange = viewModel::onWorkLoadingPointChanged,
                    label = stringResource(R.string.field_service_work_loading),
                )
                KfTextField(
                    value = uiState.workUnloadingPoint,
                    onValueChange = viewModel::onWorkUnloadingPointChanged,
                    label = stringResource(R.string.field_service_work_unloading),
                )
            }
        }
        VehicleWorkProfile.PUMP -> {
            OptionDropdown(
                label = stringResource(R.string.field_service_work_crop),
                options = uiState.cropTypes.map { it.code to it.name },
                selectedValue = uiState.workCropCode,
                onSelected = { code ->
                    val crop = uiState.cropTypes.firstOrNull { it.code == code }
                    viewModel.onWorkCropSelected(crop?.code, crop?.name)
                },
                allowEmpty = true,
            )
            KfTextField(
                value = uiState.workAreaAcres,
                onValueChange = viewModel::onWorkAreaAcresChanged,
                label = stringResource(R.string.field_service_work_area),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            KfTextField(
                value = uiState.workLitres,
                onValueChange = viewModel::onWorkLitresChanged,
                label = stringResource(R.string.field_service_work_litres),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        }
        VehicleWorkProfile.DRONE -> {
            OptionDropdown(
                label = stringResource(R.string.field_service_work_crop),
                options = uiState.cropTypes.map { it.code to it.name },
                selectedValue = uiState.workCropCode,
                onSelected = { code ->
                    val crop = uiState.cropTypes.firstOrNull { it.code == code }
                    viewModel.onWorkCropSelected(crop?.code, crop?.name)
                },
                allowEmpty = true,
            )
            KfTextField(
                value = uiState.workAreaAcres,
                onValueChange = viewModel::onWorkAreaAcresChanged,
                label = stringResource(R.string.field_service_work_area),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            OptionDropdown(
                label = stringResource(R.string.field_service_work_spray),
                options = WorkDetailsCodec.SPRAY_TYPE_OPTIONS,
                selectedValue = uiState.workSprayType,
                onSelected = viewModel::onWorkSprayTypeChanged,
                allowEmpty = true,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OptionDropdown(
    label: String,
    options: List<Pair<String, String>>,
    selectedValue: String,
    onSelected: (String) -> Unit,
    allowEmpty: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }
    val display = options.firstOrNull { it.first == selectedValue }?.second.orEmpty()
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        OutlinedTextField(
            value = display,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            if (allowEmpty) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.common_none)) },
                    onClick = {
                        onSelected("")
                        expanded = false
                    },
                )
            }
            options.forEach { (value, optionLabel) ->
                DropdownMenuItem(
                    text = { Text(optionLabel) },
                    onClick = {
                        onSelected(value)
                        expanded = false
                    },
                )
            }
        }
    }
}
