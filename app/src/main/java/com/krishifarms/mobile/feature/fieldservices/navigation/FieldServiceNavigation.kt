package com.krishifarms.mobile.feature.fieldservices.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.krishifarms.mobile.core.navigation.FieldServiceRoutes
import com.krishifarms.mobile.core.navigation.Routes
import com.krishifarms.mobile.core.security.rbac.GuardedRoute
import com.krishifarms.mobile.core.security.rbac.PermissionManager
import com.krishifarms.mobile.feature.fieldservices.presentation.form.FieldServiceFormScreen
import com.krishifarms.mobile.feature.fieldservices.presentation.list.FieldServiceListScreen

fun NavGraphBuilder.fieldServiceRoutes(
    navController: NavHostController,
    permissionManager: PermissionManager,
    onNavigateToDashboard: () -> Unit,
    guardedNavigate: (String) -> Unit,
) {
    composable(Routes.FIELD_SERVICES) {
        GuardedRoute(Routes.FIELD_SERVICES, permissionManager, onNavigateToDashboard) {
            FieldServiceListScreen(
                onBack = { navController.popBackStack() },
                onCreateClick = { guardedNavigate(FieldServiceRoutes.FORM) },
            )
        }
    }

    composable(FieldServiceRoutes.FORM) {
        GuardedRoute(FieldServiceRoutes.FORM, permissionManager, onNavigateToDashboard) {
            FieldServiceFormScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
    }
}
