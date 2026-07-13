package com.krishifarms.mobile.core.security.rbac

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.krishifarms.mobile.R

/**
 * Display names aligned with CRM `ROLE_DEFINITIONS`.
 * Prefer [displayName] with [Context] or [roleDisplayName] in Compose so Telugu locale applies.
 */
object RoleLabels {
    private val englishLabels = mapOf(
        "OWNER" to "Admin / Owner",
        "MANAGER" to "Manager",
        "SUPERVISOR" to "Farming Supervisor",
        "AGENT" to "Agent",
        "DRIVER" to "Vehicle Supervisor",
        "WORKER" to "Worker",
        "FARMER" to "Farmer",
        "ACCOUNTANT" to "Accountant",
    )

    @StringRes
    fun stringRes(code: String): Int? =
        when (code.trim().uppercase()) {
            "OWNER" -> R.string.role_owner
            "MANAGER" -> R.string.role_manager
            "SUPERVISOR" -> R.string.role_supervisor
            "AGENT" -> R.string.role_agent
            "DRIVER" -> R.string.role_driver
            "WORKER" -> R.string.role_worker
            "FARMER" -> R.string.role_farmer
            "ACCOUNTANT" -> R.string.role_accountant
            else -> null
        }

    /** English fallback (unit tests / logging). Prefer Context overload in UI. */
    fun displayName(code: String): String =
        englishLabels[code.trim().uppercase()] ?: code.trim()

    fun displayName(context: Context, code: String): String {
        val res = stringRes(code)
        return if (res != null) context.getString(res) else code.trim()
    }

    fun formatRoles(context: Context, codes: Collection<String>): String =
        codes.map { displayName(context, it) }.filter { it.isNotBlank() }.joinToString(", ")

    fun formatRoles(codes: Collection<String>): String =
        codes.map { displayName(it) }.filter { it.isNotBlank() }.joinToString(", ")
}

@Composable
fun roleDisplayName(code: String): String {
    val res = RoleLabels.stringRes(code)
    return if (res != null) stringResource(res) else code.trim()
}
