package com.krishifarms.mobile.feature.procurement.presentation.weighment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.krishifarms.mobile.R
import com.krishifarms.mobile.core.ui.components.KfPrimaryButton
import com.krishifarms.mobile.core.ui.components.KfTextField
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcurementWeighmentScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: ProcurementWeighmentViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            onSaved()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.procurement_weighment_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                },
            )
        },
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.errorMessage != null && uiState.procurement == null -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(uiState.errorMessage ?: stringResource(R.string.common_error))
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    uiState.procurement?.let { procurement ->
                        Text(
                            text = listOfNotNull(
                                procurement.farmerName ?: procurement.farmerId,
                                procurement.crop,
                                procurement.village,
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }

                    uiState.errorMessage?.let { message ->
                        Text(message, color = MaterialTheme.colorScheme.error)
                    }

                    Text(
                        text = stringResource(R.string.procurement_weighment_bags_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    uiState.bags.forEachIndexed { index, bag ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            KfTextField(
                                value = bag.weight,
                                onValueChange = { viewModel.onBagWeightChanged(bag.id, it) },
                                label = stringResource(R.string.procurement_weighment_bag_label, index + 1),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                isError = uiState.validationErrors.containsKey("bags"),
                                modifier = Modifier.weight(1f),
                            )
                            if (uiState.bags.size > 1) {
                                IconButton(onClick = { viewModel.removeBag(bag.id) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = stringResource(R.string.procurement_weighment_remove_bag),
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(onClick = viewModel::addBag, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text(stringResource(R.string.procurement_weighment_add_bag))
                    }

                    KfTextField(
                        value = uiState.tareWeight,
                        onValueChange = viewModel::onTareChanged,
                        label = stringResource(R.string.procurement_weigh_tare),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                    KfTextField(
                        value = uiState.moisture,
                        onValueChange = viewModel::onMoistureChanged,
                        label = stringResource(R.string.procurement_weigh_moisture),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )

                    uiState.totals?.let { totals ->
                        WeighmentSummaryCard(
                            totalBags = totals.bagCount,
                            grossWeightKg = totals.grossWeightKg,
                            tareWeightKg = totals.tareWeightKg,
                            netWeightKg = totals.netWeightKg,
                        )
                    }

                    if (uiState.validationErrors.containsKey("bags")) {
                        Text(
                            stringResource(R.string.procurement_weighment_bags_required),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    KfPrimaryButton(
                        onClick = viewModel::submit,
                        enabled = !uiState.isSaving && uiState.canUpdate && uiState.errorMessage == null,
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp))
                        }
                        Text(stringResource(R.string.procurement_weighment_submit))
                    }
                }
            }
        }
    }
}

@Composable
private fun WeighmentSummaryCard(
    totalBags: Int,
    grossWeightKg: Double,
    tareWeightKg: Double,
    netWeightKg: Double,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                stringResource(R.string.procurement_weighment_summary),
                style = MaterialTheme.typography.titleSmall,
            )
            SummaryRow(stringResource(R.string.procurement_field_bags), totalBags.toString())
            SummaryRow(
                stringResource(R.string.procurement_weigh_gross),
                formatKg(grossWeightKg),
            )
            SummaryRow(
                stringResource(R.string.procurement_weigh_tare),
                formatKg(tareWeightKg),
            )
            SummaryRow(
                stringResource(R.string.procurement_weigh_net),
                formatKg(netWeightKg),
                emphasized = true,
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    emphasized: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            value,
            style = if (emphasized) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal,
            color = if (emphasized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun formatKg(value: Double): String =
    String.format(Locale.getDefault(), "%.2f kg", value)
