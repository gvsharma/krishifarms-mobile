package com.krishifarms.mobile.feature.admin.domain

import androidx.annotation.StringRes
import com.krishifarms.mobile.R

enum class AdminCatalogType(
    val routeKey: String,
    @StringRes val titleRes: Int,
    val supportsCreate: Boolean = true,
    val supportsEdit: Boolean = true,
    val supportsDelete: Boolean = true,
    val readOnly: Boolean = false,
) {
    CROP_TYPES("crop_types", R.string.admin_crop_types),
    VEHICLE_TYPES("vehicle_types", R.string.admin_vehicle_types),
    ACTIVITY_TYPES("activity_types", R.string.admin_activity_types),
    BUYERS("buyers", R.string.admin_buyers),
    AGENTS("agents", R.string.admin_agents),
    VILLAGES("villages", R.string.admin_villages, supportsCreate = false, supportsEdit = false, supportsDelete = false, readOnly = true),
    EXPENSE_CATEGORIES("expense_categories", R.string.admin_expense_categories),
    PAYMENT_MODES("payment_modes", R.string.admin_payment_modes),
    ;

    companion object {
        fun fromRouteKey(key: String): AdminCatalogType? =
            entries.firstOrNull { it.routeKey == key }
    }
}
