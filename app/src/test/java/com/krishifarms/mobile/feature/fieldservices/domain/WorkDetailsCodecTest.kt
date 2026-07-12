package com.krishifarms.mobile.feature.fieldservices.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkDetailsCodecTest {

    @Test
    fun resolveProfile_mapsFleetCodes() {
        assertEquals(VehicleWorkProfile.TRACTOR, WorkDetailsCodec.resolveVehicleWorkProfile("JD_TRACTOR_2W"))
        assertEquals(VehicleWorkProfile.TROLLEY, WorkDetailsCodec.resolveVehicleWorkProfile("trolley"))
        assertEquals(VehicleWorkProfile.BOLERO, WorkDetailsCodec.resolveVehicleWorkProfile("MAHINDRA_BOLERO"))
        assertEquals(VehicleWorkProfile.DCM, WorkDetailsCodec.resolveVehicleWorkProfile("EICHER_DCM"))
        assertEquals(VehicleWorkProfile.PUMP, WorkDetailsCodec.resolveVehicleWorkProfile("FERTILIZER_PUMP"))
        assertEquals(VehicleWorkProfile.DRONE, WorkDetailsCodec.resolveVehicleWorkProfile("DRONE"))
        assertNull(WorkDetailsCodec.resolveVehicleWorkProfile("UNKNOWN"))
    }

    @Test
    fun mergeAndParse_roundTripsWorkBlock() {
        val details = VehicleWorkDetails(
            profile = "tractor",
            cropCode = "PADDY",
            cropName = "Paddy",
            areaAcres = "2.5",
            cultivationStage = "sowing",
        )
        val merged = WorkDetailsCodec.mergeIntoComments("Free note", details)!!
        assertTrue(merged.startsWith(WorkDetailsCodec.MARKER_START))
        assertTrue(merged.contains("Free note"))

        val (parsed, free) = WorkDetailsCodec.parseFromComments(merged)
        assertEquals("tractor", parsed?.profile)
        assertEquals("PADDY", parsed?.cropCode)
        assertEquals("2.5", parsed?.areaAcres)
        assertEquals("Free note", free)
    }
}
