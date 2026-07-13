package com.krishifarms.mobile.feature.fieldservices.domain.model

import com.krishifarms.mobile.R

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
        "tractor_work" to R.string.field_service_cat_tractor_work,
        "transport" to R.string.field_service_cat_transport,
        "fertiliser" to R.string.field_service_cat_fertiliser,
        "seeds" to R.string.field_service_cat_seeds,
        "agri_finance" to R.string.field_service_cat_agri_finance,
        "vehicle_ops" to R.string.field_service_cat_vehicle_ops,
        "godown" to R.string.field_service_cat_godown,
        "field_service" to R.string.field_service_cat_field_service,
    )

    fun labelRes(code: String): Int =
        ALL.firstOrNull { it.first == code }?.second ?: R.string.field_service_cat_field_service

    /** English-only fallback for non-UI callers. Prefer [labelRes] + stringResource in Compose. */
    fun label(code: String): String = when (code) {
        "tractor_work" -> "Tractor work"
        "transport" -> "Transport"
        "fertiliser" -> "Fertiliser"
        "seeds" -> "Seeds"
        "agri_finance" -> "Agri-finance"
        "vehicle_ops" -> "Vehicle ops"
        "godown" -> "Godown"
        "field_service" -> "Field service"
        else -> code
    }
}
