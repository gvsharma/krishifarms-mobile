package com.krishifarms.mobile.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.krishifarms.mobile.R

data class LocationOption(
    val id: String,
    val name: String,
)

/**
 * District → Mandal → Village cascade (CRM `/districts` → `/mandals` → `/villages`).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationCascade(
    districts: List<LocationOption>,
    mandals: List<LocationOption>,
    villages: List<LocationOption>,
    selectedDistrictId: String?,
    selectedMandalId: String?,
    selectedVillageId: String?,
    onDistrictSelected: (String?) -> Unit,
    onMandalSelected: (String?) -> Unit,
    onVillageSelected: (String?) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    var districtExpanded by remember { mutableStateOf(false) }
    var mandalExpanded by remember { mutableStateOf(false) }
    var villageExpanded by remember { mutableStateOf(false) }

    val districtLabel = districts.firstOrNull { it.id == selectedDistrictId }?.name.orEmpty()
    val mandalLabel = mandals.firstOrNull { it.id == selectedMandalId }?.name.orEmpty()
    val villageLabel = villages.firstOrNull { it.id == selectedVillageId }?.name.orEmpty()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ExposedDropdownMenuBox(
            expanded = districtExpanded,
            onExpandedChange = { if (enabled && !loading) districtExpanded = !districtExpanded },
        ) {
            OutlinedTextField(
                value = districtLabel,
                onValueChange = {},
                readOnly = true,
                enabled = enabled && !loading,
                label = { Text(stringResource(R.string.location_district)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = districtExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
            )
            ExposedDropdownMenu(
                expanded = districtExpanded,
                onDismissRequest = { districtExpanded = false },
            ) {
                districts.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.name) },
                        onClick = {
                            onDistrictSelected(option.id)
                            districtExpanded = false
                        },
                    )
                }
            }
        }

        ExposedDropdownMenuBox(
            expanded = mandalExpanded,
            onExpandedChange = {
                if (enabled && !loading && selectedDistrictId != null) {
                    mandalExpanded = !mandalExpanded
                }
            },
        ) {
            OutlinedTextField(
                value = mandalLabel,
                onValueChange = {},
                readOnly = true,
                enabled = enabled && !loading && selectedDistrictId != null,
                label = { Text(stringResource(R.string.location_mandal)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = mandalExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
            )
            ExposedDropdownMenu(
                expanded = mandalExpanded,
                onDismissRequest = { mandalExpanded = false },
            ) {
                mandals.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.name) },
                        onClick = {
                            onMandalSelected(option.id)
                            mandalExpanded = false
                        },
                    )
                }
            }
        }

        ExposedDropdownMenuBox(
            expanded = villageExpanded,
            onExpandedChange = {
                if (enabled && !loading && selectedMandalId != null) {
                    villageExpanded = !villageExpanded
                }
            },
        ) {
            OutlinedTextField(
                value = villageLabel,
                onValueChange = {},
                readOnly = true,
                enabled = enabled && !loading && selectedMandalId != null,
                label = { Text(stringResource(R.string.location_village)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = villageExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
            )
            ExposedDropdownMenu(
                expanded = villageExpanded,
                onDismissRequest = { villageExpanded = false },
            ) {
                villages.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.name) },
                        onClick = {
                            onVillageSelected(option.id)
                            villageExpanded = false
                        },
                    )
                }
            }
        }
    }
}
