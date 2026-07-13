package com.krishifarms.mobile.feature.procurement.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProcurementListData(
    val items: List<ProcurementDto>,
    val total: Int,
    val page: Int,
    @SerialName("page_size") val pageSize: Int,
)

@Serializable
data class ProcurementDto(
    val id: String,
    @SerialName("procurement_number") val procurementNumber: String,
    @SerialName("farmer_id") val farmerId: String,
    @SerialName("farmer_name") val farmerName: String? = null,
    @SerialName("crop_type_id") val cropTypeId: String,
    @SerialName("crop_type_name") val cropTypeName: String? = null,
    @SerialName("village_id") val villageId: String,
    @SerialName("village_name") val villageName: String? = null,
    @SerialName("procurement_date") val procurementDate: String,
    @SerialName("bag_count") val bagCount: Int = 0,
    @SerialName("gross_weight_kg") val grossWeightKg: Double = 0.0,
    @SerialName("net_weight_kg") val netWeightKg: Double = 0.0,
    @SerialName("moisture_pct") val moisturePct: Double? = null,
    @SerialName("rate_per_quintal") val ratePerQuintal: Double = 0.0,
    @SerialName("gross_amount") val grossAmount: Double = 0.0,
    @SerialName("deduction_amount") val deductionAmount: Double = 0.0,
    @SerialName("net_amount") val netAmount: Double = 0.0,
    val status: String = "draft",
    val notes: String? = null,
)

@Serializable
data class CreateProcurementRequest(
    @SerialName("farmer_id") val farmerId: String,
    @SerialName("crop_type_id") val cropTypeId: String,
    @SerialName("village_id") val villageId: String,
    @SerialName("procurement_date") val procurementDate: String,
    @SerialName("bag_count") val bagCount: Int = 0,
    val notes: String? = null,
)

@Serializable
data class WeighmentRequest(
    @SerialName("gross_weight_kg") val grossWeightKg: Double,
    @SerialName("tare_weight_kg") val tareWeightKg: Double = 0.0,
    @SerialName("moisture_pct") val moisturePct: Double? = null,
    @SerialName("bag_count") val bagCount: Int? = null,
)

@Serializable
data class ReasonRequest(
    val reason: String,
)

@Serializable
data class CropTypeDto(
    val id: String,
    val name: String,
    val code: String,
    @SerialName("name_te") val nameTe: String? = null,
    @SerialName("default_moisture_pct") val defaultMoisturePct: Double? = null,
    @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
data class CropTypeListData(
    val items: List<CropTypeDto>,
    val total: Int,
    val page: Int,
    @SerialName("page_size") val pageSize: Int,
)

@Serializable
data class FarmerListItemDto(
    val id: String,
    @SerialName("farmer_code") val farmerCode: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("phone_primary") val phonePrimary: String,
    @SerialName("village_id") val villageId: String,
    @SerialName("village_name") val villageName: String? = null,
    val status: String,
)

@Serializable
data class FarmerListData(
    val items: List<FarmerListItemDto>,
    val total: Int,
    val page: Int,
    @SerialName("page_size") val pageSize: Int,
)
