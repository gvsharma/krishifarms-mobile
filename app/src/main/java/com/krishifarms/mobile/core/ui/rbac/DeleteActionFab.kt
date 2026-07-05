package com.krishifarms.mobile.core.ui.rbac

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.krishifarms.mobile.R
import com.krishifarms.mobile.core.security.rbac.Permission
import com.krishifarms.mobile.core.security.rbac.PermissionManager

@Composable
fun PermissionDeleteFab(
    permissionManager: PermissionManager,
    deletePermission: Permission,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = stringResource(R.string.common_delete),
) {
    val roles = permissionManager.userContext.value?.roles.orEmpty()
    val isManagerOnly = roles.contains("MANAGER") && !roles.contains("OWNER")
    if (isManagerOnly || !permissionManager.has(deletePermission)) return

    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        Icon(Icons.Default.Delete, contentDescription = contentDescription)
    }
}
