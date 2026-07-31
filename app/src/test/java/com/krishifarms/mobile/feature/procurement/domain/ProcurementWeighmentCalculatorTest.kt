package com.krishifarms.mobile.feature.procurement.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProcurementWeighmentCalculatorTest {

    @Test
    fun totals_sumsBagWeightsAndSubtractsTare() {
        val totals = ProcurementWeighmentCalculator.totals(
            bagWeightsKg = listOf(50.0, 48.5, 51.0),
            tareWeightKg = 2.5,
        )

        assertEquals(3, totals.bagCount)
        assertEquals(149.5, totals.grossWeightKg, 0.001)
        assertEquals(2.5, totals.tareWeightKg, 0.001)
        assertEquals(147.0, totals.netWeightKg, 0.001)
    }

    @Test
    fun totals_neverReturnsNegativeNetWeight() {
        val totals = ProcurementWeighmentCalculator.totals(
            bagWeightsKg = listOf(10.0),
            tareWeightKg = 15.0,
        )

        assertEquals(0.0, totals.netWeightKg, 0.001)
    }

    @Test
    fun parseBagWeights_requiresPositiveValuesForEveryBag() {
        assertEquals(
            listOf(10.0, 20.0),
            ProcurementWeighmentCalculator.parseBagWeights(listOf("10", "20")),
        )
        assertNull(ProcurementWeighmentCalculator.parseBagWeights(listOf("10", "")))
        assertNull(ProcurementWeighmentCalculator.parseBagWeights(listOf("10", "0")))
        assertNull(ProcurementWeighmentCalculator.parseBagWeights(emptyList()))
    }
}
