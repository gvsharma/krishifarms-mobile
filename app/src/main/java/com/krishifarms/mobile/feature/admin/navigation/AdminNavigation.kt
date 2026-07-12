package com.krishifarms.mobile.feature.admin.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.krishifarms.mobile.core.security.rbac.GuardedRoute
import com.krishifarms.mobile.core.security.rbac.PermissionManager
import com.krishifarms.mobile.feature.admin.presentation.catalog.CatalogFormScreen
import com.krishifarms.mobile.feature.admin.presentation.catalog.CatalogListScreen
import com.krishifarms.mobile.feature.admin.presentation.hub.AdminHubScreen
import com.krishifarms.mobile.feature.admin.presentation.users.UserAdminFormScreen
import com.krishifarms.mobile.feature.admin.presentation.users.UserAdminListScreen

fun NavGraphBuilder.adminRoutes(
    permissionManager: PermissionManager,
    onNavigateToDashboard: () -> Unit,
    guardedNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    composable(AdminRoutes.HUB) {
        GuardedRoute(AdminRoutes.HUB, permissionManager, onNavigateToDashboard) {
            AdminHubScreen(onEntryClick = guardedNavigate)
        }
    }

    composable(
        route = AdminRoutes.CATALOG_LIST,
        arguments = listOf(navArgument(AdminRoutes.ARG_CATALOG_TYPE) { type = NavType.StringType }),
    ) { backStackEntry ->
        val catalogType = backStackEntry.arguments?.getString(AdminRoutes.ARG_CATALOG_TYPE).orEmpty()
        GuardedRoute(AdminRoutes.HUB, permissionManager, onNavigateToDashboard) {
            CatalogListScreen(
                onBack = onBack,
                onCreateClick = { guardedNavigate(AdminRoutes.catalogForm(catalogType)) },
                onEditClick = { id, title, subtitle ->
                    guardedNavigate(
                        "${AdminRoutes.catalogFormEdit(catalogType, id)}" +
                            "?initialName=${title}&initialCode=${subtitle.orEmpty()}",
                    )
                },
            )
        }
    }

    composable(
        route = "${AdminRoutes.CATALOG_FORM}?initialName={initialName}&initialCode={initialCode}",
        arguments = listOf(
            navArgument(AdminRoutes.ARG_CATALOG_TYPE) { type = NavType.StringType },
            navArgument("initialName") { type = NavType.StringType; defaultValue = "" },
            navArgument("initialCode") { type = NavType.StringType; defaultValue = "" },
        ),
    ) {
        GuardedRoute(AdminRoutes.HUB, permissionManager, onNavigateToDashboard) {
            CatalogFormScreen(onBack = onBack, onSaved = onBack)
        }
    }

    composable(
        route = "${AdminRoutes.CATALOG_FORM_EDIT}?initialName={initialName}&initialCode={initialCode}",
        arguments = listOf(
            navArgument(AdminRoutes.ARG_CATALOG_TYPE) { type = NavType.StringType },
            navArgument(AdminRoutes.ARG_ITEM_ID) { type = NavType.StringType },
            navArgument("initialName") { type = NavType.StringType; defaultValue = "" },
            navArgument("initialCode") { type = NavType.StringType; defaultValue = "" },
        ),
    ) {
        GuardedRoute(AdminRoutes.HUB, permissionManager, onNavigateToDashboard) {
            CatalogFormScreen(onBack = onBack, onSaved = onBack)
        }
    }

    composable(AdminRoutes.USERS) {
        GuardedRoute(AdminRoutes.USERS, permissionManager, onNavigateToDashboard) {
            UserAdminListScreen(
                onBack = onBack,
                onCreateClick = { guardedNavigate(AdminRoutes.USER_FORM) },
                onEditClick = { userId -> guardedNavigate(AdminRoutes.userFormEdit(userId)) },
            )
        }
    }

    composable(AdminRoutes.USER_FORM) {
        GuardedRoute(AdminRoutes.USER_FORM, permissionManager, onNavigateToDashboard) {
            UserAdminFormScreen(onBack = onBack, onSaved = onBack)
        }
    }

    composable(
        route = AdminRoutes.USER_FORM_EDIT,
        arguments = listOf(navArgument(AdminRoutes.ARG_USER_ID) { type = NavType.StringType }),
    ) {
        GuardedRoute(AdminRoutes.USER_FORM_EDIT, permissionManager, onNavigateToDashboard) {
            UserAdminFormScreen(onBack = onBack, onSaved = onBack)
        }
    }
}
