package com.krishifarms.mobile.feature.fieldservices.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FieldServiceListData(
    val items: List<FieldServiceDto>,
    val total: Int,
    val page: Int,
    @SerialName("page_size") val pageSize: Int,
)

@Serializable
data class FieldServiceDto(
    val id: String,
    @SerialName("record_number") val recordNumber: String,
    @SerialName("service_category") val serviceCategory: String,
    @SerialName("activity_type_id") val activityTypeId: String? = null,
    @SerialName("activity_type_name") val activityTypeName: String? = null,
    @SerialName("farmer_id") val farmerId: String? = null,
    @SerialName("farmer_name") val farmerName: String? = null,
    @SerialName("vehicle_type_id") val vehicleTypeId: String? = null,
    @SerialName("vehicle_type_name") val vehicleTypeName: String? = null,
    @SerialName("service_date") val serviceDate: String,
    val location: String? = null,
    val hours: String? = null,
    @SerialName("diesel_amount") val dieselAmount: String = "0",
    @SerialName("advance_amount") val advanceAmount: String = "0",
    @SerialName("total_amount") val totalAmount: String = "0",
    @SerialName("pending_amount") val pendingAmount: String = "0",
    val status: String = "open",
    val comments: String? = null,
)

@Serializable
data class CreateFieldServiceRequest(
    @SerialName("service_category") val serviceCategory: String,
    @SerialName("service_date") val serviceDate: String,
    @SerialName("activity_type_id") val activityTypeId: String? = null,
    @SerialName("farmer_id") val farmerId: String? = null,
    @SerialName("vehicle_type_id") val vehicleTypeId: String? = null,
    val location: String? = null,
    val hours: String? = null,
    @SerialName("diesel_amount") val dieselAmount: String = "0",
    @SerialName("advance_amount") val advanceAmount: String = "0",
    @SerialName("total_amount") val totalAmount: String = "0",
    @SerialName("pending_amount") val pendingAmount: String = "0",
    val status: String = "open",
    val comments: String? = null,
)

@Serializable
data class FieldServiceFarmerOption(
    val id: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("village_name") val villageName: String? = null,
)

@Serializable
data class FieldServiceFarmerListData(
    val items: List<FieldServiceFarmerOption>,
    val total: Int,
    val page: Int,
    @SerialName("page_size") val pageSize: Int,
)
