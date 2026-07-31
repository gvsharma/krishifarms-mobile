package com.krishifarms.mobile.feature.procurement.domain

data class WeighmentTotals(
    val bagCount: Int,
    val grossWeightKg: Double,
    val tareWeightKg: Double,
    val netWeightKg: Double,
)

object ProcurementWeighmentCalculator {
    fun totals(
        bagWeightsKg: List<Double>,
        tareWeightKg: Double,
    ): WeighmentTotals {
        val gross = bagWeightsKg.sum()
        val tare = tareWeightKg.coerceAtLeast(0.0)
        return WeighmentTotals(
            bagCount = bagWeightsKg.size,
            grossWeightKg = gross,
            tareWeightKg = tare,
            netWeightKg = (gross - tare).coerceAtLeast(0.0),
        )
    }

    fun parseBagWeights(entries: List<String>): List<Double>? {
        if (entries.isEmpty()) return null
        val weights = entries.mapNotNull { entry ->
            val trimmed = entry.trim()
            if (trimmed.isEmpty()) return null
            trimmed.toDoubleOrNull()?.takeIf { it > 0 }
        }
        return if (weights.size == entries.size) weights else null
    }
}
