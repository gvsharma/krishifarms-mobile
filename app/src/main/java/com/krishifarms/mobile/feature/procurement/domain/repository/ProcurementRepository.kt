package com.krishifarms.mobile.feature.procurement.domain.repository

import com.krishifarms.mobile.feature.procurement.domain.model.BuyerOption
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
    val moisture: Double = 0.0,
    val rate: Double = 0.0,
    val notes: String? = null,
)

data class ProcurementReferenceData(
    val farmers: List<FarmerOption>,
    val crops: List<CropTypeOption>,
    val buyers: List<BuyerOption>,
)

interface ProcurementRepository {
    fun observeProcurements(): Flow<List<Procurement>>
    fun observeProcurement(id: String): Flow<Procurement?>
    fun observeFarmerOptions(): Flow<List<FarmerOption>>
    suspend fun loadReferenceData(): Result<ProcurementReferenceData>
    suspend fun createProcurement(input: CreateProcurementInput): Result<String>
    suspend fun submitProcurement(id: String): Result<Unit>
    suspend fun recordWeighment(
        id: String,
        grossWeightKg: Double,
        tareWeightKg: Double,
        moisturePct: Double?,
        bagCount: Int?,
    ): Result<Unit>
    suspend fun applyPrice(id: String): Result<Unit>
    suspend fun confirmProcurement(id: String): Result<Unit>
    suspend fun cancelProcurement(id: String, reason: String): Result<Unit>
    suspend fun reverseProcurement(id: String, reason: String): Result<Unit>
    suspend fun refreshFromServer()
    suspend fun syncPending()
}
