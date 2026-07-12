package com.krishifarms.mobile.core.security.rbac

/**
 * Display names aligned with CRM `ROLE_DEFINITIONS` in `app/shared/permissions.py`
 * (migration 024 / Admin Platform role model).
 */
object RoleLabels {
    private val labels = mapOf(
        "OWNER" to "Admin / Owner",
        "MANAGER" to "Manager",
        "SUPERVISOR" to "Farming Supervisor",
        "AGENT" to "Agent",
        "DRIVER" to "Vehicle Supervisor",
        "WORKER" to "Worker",
        "FARMER" to "Farmer",
        "ACCOUNTANT" to "Accountant",
    )

    fun displayName(code: String): String =
        labels[code.trim().uppercase()] ?: code.trim()

    fun formatRoles(codes: Collection<String>): String =
        codes.map { displayName(it) }.filter { it.isNotBlank() }.joinToString(", ")
}
