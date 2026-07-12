package com.krishifarms.mobile.feature.fieldservices.domain.repository

import com.krishifarms.mobile.feature.fieldservices.data.remote.dto.FieldServiceFarmerOption
import com.krishifarms.mobile.feature.fieldservices.domain.model.FieldServiceRecord

data class CreateFieldServiceInput(
    val serviceCategory: String,
    val serviceDate: String,
    val farmerId: String?,
    val vehicleTypeId: String? = null,
    val location: String?,
    val hours: String?,
    val dieselAmount: String,
    val totalAmount: String,
    val comments: String?,
)

interface FieldServiceRepository {
    suspend fun listRecords(serviceCategory: String? = null): Result<List<FieldServiceRecord>>
    suspend fun createRecord(input: CreateFieldServiceInput): Result<FieldServiceRecord>
    suspend fun listFarmers(): Result<List<FieldServiceFarmerOption>>
}
