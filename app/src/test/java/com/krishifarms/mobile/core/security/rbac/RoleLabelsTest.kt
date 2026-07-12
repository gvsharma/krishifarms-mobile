package com.krishifarms.mobile.core.security.rbac

import org.junit.Assert.assertEquals
import org.junit.Test

class RoleLabelsTest {

    @Test
    fun displayName_mapsErpRoles() {
        assertEquals("Admin / Owner", RoleLabels.displayName("OWNER"))
        assertEquals("Manager", RoleLabels.displayName("MANAGER"))
        assertEquals("Farming Supervisor", RoleLabels.displayName("SUPERVISOR"))
        assertEquals("Vehicle Supervisor", RoleLabels.displayName("DRIVER"))
        assertEquals("Agent", RoleLabels.displayName("AGENT"))
        assertEquals("Farmer", RoleLabels.displayName("FARMER"))
        assertEquals("Accountant", RoleLabels.displayName("ACCOUNTANT"))
    }

    @Test
    fun formatRoles_joinsDisplayNames() {
        assertEquals(
            "Admin / Owner, Vehicle Supervisor",
            RoleLabels.formatRoles(listOf("OWNER", "DRIVER")),
        )
    }
}
