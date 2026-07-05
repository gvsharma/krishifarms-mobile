package com.krishifarms.mobile.feature.procurement.data.mapper

import com.krishifarms.mobile.core.common.SyncStatus
import com.krishifarms.mobile.core.database.entity.ProcurementEntity
import com.krishifarms.mobile.core.database.entity.ProcurementWithFarmer
import com.krishifarms.mobile.core.database.entity.SyncMetadata
import com.krishifarms.mobile.feature.procurement.data.remote.dto.ProcurementDto
import com.krishifarms.mobile.feature.procurement.domain.model.Procurement

fun ProcurementWithFarmer.toDomain(): Procurement = procurement.toDomain(
    farmerName = farmerName,
    farmerVillage = farmerVillage,
)

fun ProcurementEntity.toDomain(
    farmerName: String? = null,
    farmerVillage: String? = null,
): Procurement = Procurement(
    id = id,
    serverId = serverId,
    procurementNumber = procurementNumber,
    farmerId = farmerId,
    farmerName = farmerName,
    farmerVillage = farmerVillage,
    crop = crop,
    village = village,
    bags = bags,
    weight = weight,
    moisture = moisture,
    rate = rate,
    deductions = deductions,
    netAmount = netAmount,
    status = status,
    procurementDate = procurementDate,
    localImagePath = localImagePath,
    localBillPath = localBillPath,
    remoteImageUrl = remoteImageUrl,
    remoteBillUrl = remoteBillUrl,
    syncStatus = sync.syncStatus,
    createdAt = createdAt,
)

fun ProcurementDto.toEntity(existing: ProcurementEntity? = null): ProcurementEntity {
    val createdAtMillis = existing?.createdAt ?: System.currentTimeMillis()
    return ProcurementEntity(
        id = existing?.id ?: id,
        serverId = id,
        procurementNumber = procurementNumber,
        farmerId = farmerId,
        crop = cropTypeName ?: cropTypeId,
        village = villageName ?: villageId,
        bags = bagCount,
        weight = netWeightKg,
        moisture = moisturePct ?: 0.0,
        rate = ratePerQuintal,
        deductions = deductionAmount,
        netAmount = netAmount,
        status = status,
        procurementDate = procurementDate,
        localImagePath = existing?.localImagePath,
        localBillPath = existing?.localBillPath,
        remoteImageUrl = existing?.remoteImageUrl,
        remoteBillUrl = existing?.remoteBillUrl,
        createdAt = createdAtMillis,
        sync = SyncMetadata(
            syncStatus = SyncStatus.SYNCED,
            lastSyncedAt = System.currentTimeMillis(),
            localUpdatedAt = existing?.sync?.localUpdatedAt ?: createdAtMillis,
        ),
    )
}
