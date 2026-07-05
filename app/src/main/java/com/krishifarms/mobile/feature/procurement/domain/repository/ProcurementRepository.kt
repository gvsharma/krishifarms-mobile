package com.krishifarms.mobile.feature.procurement.domain.repository

import com.krishifarms.mobile.feature.procurement.domain.model.CropTypeOption
import com.krishifarms.mobile.feature.procurement.domain.model.FarmerOption
import com.krishifarms.mobile.feature.procurement.domain.model.Procurement
import kotlinx.coroutines.flow.Flow

data class CreateProcurementInput(
    val farmerId: String,
    val farmerServerId: String,
    val cropTypeId: String,
    val cropName: String,
    val villageId: String,
    val villageName: String,
    val bags: Int,
    val weight: Double,
)

interface ProcurementRepository {
    fun observeProcurements(): Flow<List<Procurement>>
    fun observeProcurement(id: String): Flow<Procurement?>
    fun observeFarmerOptions(): Flow<List<FarmerOption>>
    suspend fun loadReferenceData(): Result<Pair<List<FarmerOption>, List<CropTypeOption>>>
    suspend fun createProcurement(input: CreateProcurementInput): Result<String>
    suspend fun refreshFromServer()
    suspend fun syncPending()
}
