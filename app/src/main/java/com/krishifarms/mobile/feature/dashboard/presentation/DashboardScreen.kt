package com.krishifarms.mobile.feature.dashboard.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.krishifarms.mobile.R
import com.krishifarms.mobile.core.navigation.Routes
import com.krishifarms.mobile.feature.admin.navigation.AdminRoutes
import com.krishifarms.mobile.core.security.rbac.Permission
import com.krishifarms.mobile.core.security.session.UserContext
import com.krishifarms.mobile.feature.dashboard.presentation.components.DashboardStatCard
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

private data class DashboardQuickAction(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onCardClick: (DashboardCardType) -> Unit,
    onQuickAction: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()

    when (val state = uiState) {
        DashboardUiState.Loading -> DashboardLoadingState(modifier = modifier)

        DashboardUiState.Empty -> DashboardEmptyState(
            modifier = modifier,
            userName = session?.user?.name.orEmpty(),
            quickActions = session.quickActions(),
            onQuickAction = onQuickAction,
            onRefresh = viewModel::refresh,
        )

        is DashboardUiState.Error -> DashboardErrorState(
            modifier = modifier,
            message = state.message,
            onRetry = viewModel::retry,
        )

        is DashboardUiState.Success -> PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            DashboardContent(
                state = state,
                userName = session?.user?.name.orEmpty(),
                quickActions = session.quickActions(),
                onCardClick = onCardClick,
                onQuickAction = onQuickAction,
            )
        }
    }
}

@Composable
private fun DashboardContent(
    state: DashboardUiState.Success,
    userName: String,
    quickActions: List<DashboardQuickAction>,
    onCardClick: (DashboardCardType) -> Unit,
    onQuickAction: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            DashboardGreetingHeader(
                userName = userName,
                lastUpdatedAt = state.lastUpdatedAt,
                isFromCache = state.isFromCache,
            )
        }

        if (quickActions.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                DashboardQuickActionsRow(
                    actions = quickActions,
                    onQuickAction = onQuickAction,
                )
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = stringResource(R.string.dashboard_summary_section),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        items(
            items = state.cards,
            key = { it.type.name },
        ) { card ->
            DashboardStatCard(
                type = card.type,
                metric = card.metric,
                icon = card.type.icon(),
                onClick = { onCardClick(card.type) },
            )
        }
    }
}

@Composable
private fun DashboardGreetingHeader(
    userName: String,
    lastUpdatedAt: Long?,
    isFromCache: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = greetingText(userName),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(R.string.dashboard_home_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (lastUpdatedAt != null) {
            val subtitle = buildString {
                append(
                    stringResource(
                        R.string.dashboard_last_updated,
                        DateFormat.getDateTimeInstance().format(Date(lastUpdatedAt)),
                    ),
                )
                if (isFromCache) {
                    append(" • ")
                    append(stringResource(R.string.dashboard_cached_data))
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun greetingText(userName: String): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greetingRes = when {
        hour < 12 -> R.string.dashboard_greeting_morning
        hour < 17 -> R.string.dashboard_greeting_afternoon
        else -> R.string.dashboard_greeting_evening
    }
    val greeting = stringResource(greetingRes)
    return if (userName.isBlank()) {
        greeting
    } else {
        stringResource(R.string.dashboard_greeting_named, greeting, userName)
    }
}

@Composable
private fun DashboardQuickActionsRow(
    actions: List<DashboardQuickAction>,
    onQuickAction: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.dashboard_quick_actions),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            actions.forEach { action ->
                AssistChip(
                    onClick = { onQuickAction(action.route) },
                    label = { Text(stringResource(action.labelRes)) },
                    leadingIcon = {
                        Icon(
                            imageVector = action.icon,
                            contentDescription = null,
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        leadingIconContentColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }
    }
}

@Composable
private fun DashboardLoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Text(
                text = stringResource(R.string.common_loading),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DashboardEmptyState(
    userName: String,
    quickActions: List<DashboardQuickAction>,
    onQuickAction: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        DashboardGreetingHeader(
            userName = userName,
            lastUpdatedAt = null,
            isFromCache = false,
        )
        if (quickActions.isNotEmpty()) {
            DashboardQuickActionsRow(
                actions = quickActions,
                onQuickAction = onQuickAction,
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.dashboard_empty_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.dashboard_empty_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onRefresh) {
                Text(stringResource(R.string.common_retry))
            }
        }
    }
}

@Composable
private fun DashboardErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
        ) {
            Text(
                text = stringResource(R.string.common_error),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onRetry) {
                Text(stringResource(R.string.common_retry))
            }
        }
    }
}

@Composable
private fun DashboardCardType.icon(): ImageVector {
    return when (this) {
        DashboardCardType.TODAYS_PROCUREMENT -> Icons.Outlined.ShoppingCart
        DashboardCardType.TODAYS_EXPENSES -> Icons.Outlined.AttachMoney
        DashboardCardType.TODAYS_COLLECTIONS -> Icons.Outlined.AccountBalanceWallet
        DashboardCardType.PENDING_FARMER_PAYMENTS -> Icons.Outlined.Payments
        DashboardCardType.PENDING_COLLECTIONS -> Icons.Outlined.Assignment
        DashboardCardType.WORKER_ATTENDANCE -> Icons.Outlined.Groups
        DashboardCardType.ACTIVE_RENTALS -> Icons.Outlined.HomeWork
    }
}

private fun UserContext?.quickActions(): List<DashboardQuickAction> {
    if (this == null) return emptyList()
    val candidates = listOf(
        DashboardQuickAction(Routes.FARMERS, R.string.nav_farmers, Icons.Outlined.People)
            to (accessibleModules.contains("farmers") || permissions.contains(Permission.FARMER_VIEW)),
        DashboardQuickAction(Routes.PROCUREMENT, R.string.nav_procurement, Icons.Outlined.ShoppingCart)
            to (accessibleModules.contains("procurement") || permissions.contains(Permission.PROCUREMENT_VIEW)),
        DashboardQuickAction(Routes.DOCUMENTS, R.string.nav_documents, Icons.Outlined.Description)
            to (accessibleModules.contains("documents") || permissions.contains(Permission.DOCUMENT_VIEW)),
        DashboardQuickAction(AdminRoutes.HUB, R.string.nav_admin, Icons.Outlined.AdminPanelSettings)
            to (
                accessibleModules.contains("admin") ||
                    permissions.contains(Permission.SETTINGS_MANAGE) ||
                    permissions.contains(Permission.USER_MANAGE) ||
                    roles.contains("OWNER") ||
                    roles.contains("MANAGER")
                ),
    )
    return candidates.filter { it.second }.map { it.first }
}
