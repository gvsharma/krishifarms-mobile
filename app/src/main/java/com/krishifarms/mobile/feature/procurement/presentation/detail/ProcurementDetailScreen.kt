package com.krishifarms.mobile.feature.procurement.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.krishifarms.mobile.R
import com.krishifarms.mobile.core.locale.domainStatusLabel
import com.krishifarms.mobile.core.ui.components.KfPrimaryButton
import com.krishifarms.mobile.core.ui.components.SyncStatusIcon
import com.krishifarms.mobile.core.ui.components.syncStatusLabel
import com.krishifarms.mobile.feature.comments.presentation.CommentThread
import com.krishifarms.mobile.feature.procurement.domain.model.Procurement
import java.io.File
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcurementDetailScreen(
    onBack: () -> Unit,
    viewModel: ProcurementDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.procurement_detail_title)) },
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
            uiState.procurement == null -> {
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
                val procurement = checkNotNull(uiState.procurement)
                ProcurementDetailContent(
                    procurement = procurement,
                    currencyFormat = currencyFormat,
                    isWorking = uiState.isWorking,
                    actionMessage = uiState.actionMessage,
                    canCancel = uiState.canCancel,
                    canReverse = uiState.canReverse,
                    onSubmit = viewModel::submit,
                    onOpenWeigh = viewModel::openWeighDialog,
                    onApplyPrice = viewModel::applyPrice,
                    onConfirm = viewModel::confirm,
                    onOpenCancel = viewModel::openCancelDialog,
                    onOpenReverse = viewModel::openReverseDialog,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                )
            }
        }
    }

    if (uiState.weighDialogOpen) {
        AlertDialog(
            onDismissRequest = viewModel::closeWeighDialog,
            title = { Text(stringResource(R.string.procurement_action_weigh)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = uiState.grossWeight,
                        onValueChange = viewModel::onGrossChange,
                        label = { Text(stringResource(R.string.procurement_weigh_gross)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = uiState.tareWeight,
                        onValueChange = viewModel::onTareChange,
                        label = { Text(stringResource(R.string.procurement_weigh_tare)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = uiState.moisture,
                        onValueChange = viewModel::onMoistureChange,
                        label = { Text(stringResource(R.string.procurement_weigh_moisture)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = uiState.bagCount,
                        onValueChange = viewModel::onBagCountChange,
                        label = { Text(stringResource(R.string.procurement_field_bags)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::submitWeighment, enabled = !uiState.isWorking) {
                    Text(stringResource(R.string.common_save))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::closeWeighDialog) {
                    Text(stringResource(R.string.common_cancel))
                }
            },
        )
    }

    if (uiState.cancelDialogOpen) {
        ReasonDialog(
            title = stringResource(R.string.procurement_action_cancel),
            reason = uiState.cancelReason,
            onReasonChange = viewModel::onCancelReasonChange,
            confirmLabel = stringResource(R.string.procurement_action_cancel),
            isWorking = uiState.isWorking,
            onConfirm = viewModel::submitCancel,
            onDismiss = viewModel::closeCancelDialog,
        )
    }

    if (uiState.reverseDialogOpen) {
        ReasonDialog(
            title = stringResource(R.string.procurement_action_reverse),
            reason = uiState.reverseReason,
            onReasonChange = viewModel::onReverseReasonChange,
            confirmLabel = stringResource(R.string.procurement_action_reverse),
            isWorking = uiState.isWorking,
            onConfirm = viewModel::submitReverse,
            onDismiss = viewModel::closeReverseDialog,
        )
    }
}

@Composable
private fun ReasonDialog(
    title: String,
    reason: String,
    onReasonChange: (String) -> Unit,
    confirmLabel: String,
    isWorking: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = reason,
                onValueChange = onReasonChange,
                label = { Text(stringResource(R.string.procurement_reason_label)) },
                supportingText = { Text(stringResource(R.string.procurement_reason_hint)) },
                singleLine = false,
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = !isWorking && reason.trim().length >= 3,
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        },
    )
}

@Composable
private fun ProcurementDetailContent(
    procurement: Procurement,
    currencyFormat: NumberFormat,
    isWorking: Boolean,
    actionMessage: String?,
    canCancel: Boolean,
    canReverse: Boolean,
    onSubmit: () -> Unit,
    onOpenWeigh: () -> Unit,
    onApplyPrice: () -> Unit,
    onConfirm: () -> Unit,
    onOpenCancel: () -> Unit,
    onOpenReverse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        procurement.procurementNumber?.let { number ->
            DetailField(stringResource(R.string.procurement_field_ticket), number)
        }
        DetailField(stringResource(R.string.procurement_field_status), domainStatusLabel(procurement.status))
        RowWithSyncStatus(
            label = stringResource(R.string.procurement_field_farmer),
            value = procurement.farmerName ?: procurement.farmerId,
            syncStatus = procurement.syncStatus,
        )
        DetailField(stringResource(R.string.procurement_field_crop), procurement.crop)
        DetailField(stringResource(R.string.procurement_field_village), procurement.village)
        DetailField(stringResource(R.string.procurement_field_bags), procurement.bags.toString())
        DetailField(stringResource(R.string.procurement_field_weight), "${procurement.weight} kg")
        DetailField(stringResource(R.string.procurement_field_moisture), "${procurement.moisture}%")
        DetailField(stringResource(R.string.procurement_field_rate), currencyFormat.format(procurement.rate))
        DetailField(stringResource(R.string.procurement_field_deductions), currencyFormat.format(procurement.deductions))
        DetailField(
            stringResource(R.string.procurement_field_net_amount),
            currencyFormat.format(procurement.netAmount),
            emphasized = true,
        )

        WorkflowActions(
            status = procurement.status,
            synced = procurement.serverId != null,
            isWorking = isWorking,
            canCancel = canCancel,
            canReverse = canReverse,
            onSubmit = onSubmit,
            onOpenWeigh = onOpenWeigh,
            onApplyPrice = onApplyPrice,
            onConfirm = onConfirm,
            onOpenCancel = onOpenCancel,
            onOpenReverse = onOpenReverse,
        )

        actionMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        if (isWorking) {
            Text(stringResource(R.string.procurement_workflow_busy), style = MaterialTheme.typography.bodySmall)
        }

        AttachmentSection(
            title = stringResource(R.string.procurement_field_image),
            localPath = procurement.localImagePath,
            remoteUrl = procurement.remoteImageUrl,
        )
        AttachmentSection(
            title = stringResource(R.string.procurement_field_bill),
            localPath = procurement.localBillPath,
            remoteUrl = procurement.remoteBillUrl,
        )

        val commentEntityId = procurement.serverId ?: procurement.id
        CommentThread(
            entityType = "procurement",
            entityId = commentEntityId,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun WorkflowActions(
    status: String,
    synced: Boolean,
    isWorking: Boolean,
    canCancel: Boolean,
    canReverse: Boolean,
    onSubmit: () -> Unit,
    onOpenWeigh: () -> Unit,
    onApplyPrice: () -> Unit,
    onConfirm: () -> Unit,
    onOpenCancel: () -> Unit,
    onOpenReverse: () -> Unit,
) {
    if (!synced) {
        Text(
            "Sync this draft to the server before workflow actions.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }

    val showForward = status in setOf("draft", "pending_weighment", "weighed", "priced")
    val showCancel = canCancel && status in ProcurementDetailViewModel.CANCELLABLE_STATUSES
    val showReverse = canReverse && status == "confirmed"

    if (!showForward && !showCancel && !showReverse) return

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when (status) {
            "draft" -> KfPrimaryButton(
                text = stringResource(R.string.procurement_action_submit),
                onClick = onSubmit,
                enabled = !isWorking,
            )
            "pending_weighment" -> KfPrimaryButton(
                text = stringResource(R.string.procurement_action_weigh),
                onClick = onOpenWeigh,
                enabled = !isWorking,
            )
            "weighed" -> KfPrimaryButton(
                text = stringResource(R.string.procurement_action_price),
                onClick = onApplyPrice,
                enabled = !isWorking,
            )
            "priced" -> KfPrimaryButton(
                text = stringResource(R.string.procurement_action_confirm),
                onClick = onConfirm,
                enabled = !isWorking,
            )
        }
        if (showReverse) {
            OutlinedButton(
                onClick = onOpenReverse,
                enabled = !isWorking,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.procurement_action_reverse))
            }
        }
        if (showCancel) {
            OutlinedButton(
                onClick = onOpenCancel,
                enabled = !isWorking,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.procurement_action_cancel))
            }
        }
    }
}

@Composable
private fun RowWithSyncStatus(
    label: String,
    value: String,
    syncStatus: com.krishifarms.mobile.core.common.SyncStatus,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                SyncStatusIcon(status = syncStatus)
                Spacer(Modifier.padding(4.dp))
                Text(syncStatusLabel(syncStatus), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun DetailField(
    label: String,
    value: String,
    emphasized: Boolean = false,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                style = if (emphasized) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
                fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal,
                color = if (emphasized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun AttachmentSection(
    title: String,
    localPath: String?,
    remoteUrl: String?,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            val model = when {
                !localPath.isNullOrBlank() && File(localPath).exists() -> localPath
                !remoteUrl.isNullOrBlank() -> remoteUrl
                else -> null
            }
            if (model != null) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(model)
                        .crossfade(true)
                        .build(),
                    contentDescription = title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Text(
                    stringResource(R.string.procurement_no_attachment),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
