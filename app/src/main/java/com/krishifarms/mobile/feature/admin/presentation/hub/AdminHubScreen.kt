package com.krishifarms.mobile.feature.admin.presentation.hub

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.krishifarms.mobile.R
import com.krishifarms.mobile.core.ui.components.KfCard
import com.krishifarms.mobile.feature.admin.domain.AdminCatalogType
import com.krishifarms.mobile.feature.admin.navigation.AdminRoutes

data class AdminHubEntry(
    val route: String,
    @StringRes val titleRes: Int,
    val icon: ImageVector,
)

private val catalogEntries = listOf(
    AdminHubEntry(AdminRoutes.catalogList(AdminCatalogType.CROP_TYPES.routeKey), R.string.admin_crop_types, Icons.Default.Agriculture),
    AdminHubEntry(AdminRoutes.catalogList(AdminCatalogType.VEHICLE_TYPES.routeKey), R.string.admin_vehicle_types, Icons.Default.DirectionsCar),
    AdminHubEntry(AdminRoutes.catalogList(AdminCatalogType.ACTIVITY_TYPES.routeKey), R.string.admin_activity_types, Icons.Default.WorkOutline),
    AdminHubEntry(AdminRoutes.catalogList(AdminCatalogType.BUYERS.routeKey), R.string.admin_buyers, Icons.Default.Store),
    AdminHubEntry(AdminRoutes.catalogList(AdminCatalogType.AGENTS.routeKey), R.string.admin_agents, Icons.Default.Groups),
    AdminHubEntry(AdminRoutes.catalogList(AdminCatalogType.VILLAGES.routeKey), R.string.admin_villages, Icons.Default.LocationCity),
    AdminHubEntry(AdminRoutes.catalogList(AdminCatalogType.EXPENSE_CATEGORIES.routeKey), R.string.admin_expense_categories, Icons.Default.Category),
    AdminHubEntry(AdminRoutes.catalogList(AdminCatalogType.PAYMENT_MODES.routeKey), R.string.admin_payment_modes, Icons.Default.Payments),
)

@Composable
fun AdminHubScreen(
    onEntryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val entries = catalogEntries + AdminHubEntry(AdminRoutes.USERS, R.string.admin_users, Icons.Default.People)

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(2) }) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.admin_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(R.string.admin_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(entries, key = { it.route }) { entry ->
            KfCard(onClick = { onEntryClick(entry.route) }, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(entry.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(stringResource(entry.titleRes), style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}
