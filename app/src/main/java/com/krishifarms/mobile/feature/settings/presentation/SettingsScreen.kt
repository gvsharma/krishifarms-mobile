package com.krishifarms.mobile.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.krishifarms.mobile.R
import com.krishifarms.mobile.core.locale.LocalePreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onLogout: () -> Unit,
    onOpenSyncDebug: () -> Unit = {},
    onOpenAdmin: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.settings_title)) })
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_profile_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = uiState.userName.ifBlank { stringResource(R.string.settings_profile_unknown) },
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = uiState.userMobile,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (uiState.rolesLabel.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.settings_role_label, uiState.rolesLabel),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_language_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.settings_language_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilterChip(
                            selected = uiState.localeTag == LocalePreferences.LOCALE_EN,
                            onClick = { viewModel.setLocale(LocalePreferences.LOCALE_EN) },
                            enabled = !uiState.localeUpdating,
                            label = { Text(stringResource(R.string.settings_language_english)) },
                        )
                        FilterChip(
                            selected = uiState.localeTag == LocalePreferences.LOCALE_TE,
                            onClick = { viewModel.setLocale(LocalePreferences.LOCALE_TE) },
                            enabled = !uiState.localeUpdating,
                            label = { Text(stringResource(R.string.settings_language_telugu)) },
                        )
                        if (uiState.localeUpdating) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(start = 4.dp),
                                strokeWidth = 2.dp,
                            )
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_this_device_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    SettingsLabeledValue(
                        label = stringResource(R.string.settings_field_device_model),
                        value = uiState.deviceModel.ifBlank { stringResource(R.string.settings_value_unknown) },
                    )
                    SettingsLabeledValue(
                        label = stringResource(R.string.settings_field_android_version),
                        value = uiState.androidVersion.ifBlank { stringResource(R.string.settings_value_unknown) },
                    )
                    SettingsLabeledValue(
                        label = stringResource(R.string.settings_field_version),
                        value = uiState.appVersion,
                    )
                    SettingsLabeledValue(
                        label = stringResource(R.string.settings_field_device_id),
                        value = uiState.deviceId,
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_sessions_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        OutlinedButton(onClick = viewModel::refreshSessions) {
                            Text(stringResource(R.string.settings_sessions_refresh))
                        }
                    }
                    Text(
                        text = stringResource(R.string.settings_sessions_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    when {
                        uiState.sessionsLoading -> {
                            CircularProgressIndicator(modifier = Modifier.padding(8.dp))
                        }
                        uiState.sessionsError != null -> {
                            Text(
                                text = uiState.sessionsError ?: stringResource(R.string.common_error),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        uiState.sessions.isEmpty() -> {
                            Text(
                                text = stringResource(R.string.settings_sessions_empty),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        else -> {
                            uiState.sessions.forEach { session ->
                                ListItem(
                                    headlineContent = {
                                        Text(
                                            if (session.isThisDevice) {
                                                stringResource(R.string.settings_session_this_device)
                                            } else {
                                                session.deviceId
                                                    ?: stringResource(R.string.settings_session_unknown_device)
                                            },
                                        )
                                    },
                                    supportingContent = {
                                        Text(
                                            stringResource(
                                                R.string.settings_session_created_at,
                                                session.createdAt,
                                            ),
                                        )
                                    },
                                    trailingContent = {
                                        if (!session.isThisDevice) {
                                            IconButton(onClick = { viewModel.revokeSession(session.id) }) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = stringResource(
                                                        R.string.settings_session_revoke,
                                                    ),
                                                )
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.settings_sync_debug)) },
                    supportingContent = { Text(stringResource(R.string.settings_sync_debug_subtitle)) },
                    leadingContent = {
                        Icon(Icons.Default.Sync, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(
                    onClick = onOpenSyncDebug,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp),
                ) {
                    Text(stringResource(R.string.settings_open_sync_debug))
                }
            }

            if (uiState.canOpenAdmin) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.admin_title)) },
                        supportingContent = { Text(stringResource(R.string.admin_subtitle)) },
                        leadingContent = {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp),
                    ) {
                        Text(stringResource(R.string.admin_open_hub))
                    }
                }
            }

            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Text(
                    text = stringResource(R.string.logout_button),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun SettingsLabeledValue(
    label: String,
    value: String,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = value,
        style = MaterialTheme.typography.bodyLarge,
    )
}
