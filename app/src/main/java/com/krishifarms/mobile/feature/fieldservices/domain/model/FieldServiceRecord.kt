package com.krishifarms.mobile.feature.fieldservices.domain.model

data class FieldServiceRecord(
    val id: String,
    val recordNumber: String,
    val serviceCategory: String,
    val farmerName: String?,
    val serviceDate: String,
    val location: String?,
    val hours: String?,
    val dieselAmount: String,
    val totalAmount: String,
    val status: String,
    val comments: String?,
)

object FieldServiceCategories {
    val ALL = listOf(
        "tractor_work" to "Tractor work",
        "transport" to "Transport",
        "fertiliser" to "Fertiliser",
        "seeds" to "Seeds",
        "agri_finance" to "Agri-finance",
        "vehicle_ops" to "Vehicle ops",
        "godown" to "Godown",
        "field_service" to "Field service",
    )

    fun label(code: String): String = ALL.firstOrNull { it.first == code }?.second ?: code
}
