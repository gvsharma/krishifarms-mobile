package com.krishifarms.mobile.core.sync.handler

import com.krishifarms.mobile.core.common.SyncStatus
import com.krishifarms.mobile.core.database.dao.FarmerDao
import com.krishifarms.mobile.core.database.entity.SyncOperationEntity
import com.krishifarms.mobile.feature.farmer.data.mapper.toEntity
import com.krishifarms.mobile.core.network.FarmerApiService
import com.krishifarms.mobile.core.network.dto.FarmerDtos
import com.krishifarms.mobile.core.sync.domain.RemoteEntitySnapshot
import com.krishifarms.mobile.core.sync.domain.SyncEntityType
import com.krishifarms.mobile.core.sync.domain.SyncHandler
import com.krishifarms.mobile.core.sync.domain.SyncHandlerResult
import com.krishifarms.mobile.core.sync.domain.SyncOperationType
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FarmerSyncHandler @Inject constructor(
    private val farmerApi: FarmerApiService,
    private val farmerDao: FarmerDao,
    json: Json,
) : SyncHandler, BaseSyncHandler(json) {

    override val entityType: SyncEntityType = SyncEntityType.FARMER

    override suspend fun execute(operation: SyncOperationEntity): SyncHandlerResult {
        val payload = json.decodeFromString<FarmerSyncPayload>(operation.payloadJson)
        val serverId = operation.entityId.removePrefix("local_").let { stripped ->
            if (stripped == operation.entityId && operation.entityId.startsWith("local_")) {
                null
            } else {
                operation.entityId.takeIf { !it.startsWith("local_") }
            }
        }

        val notes = buildString {
            if (payload.bankDetails.isNotBlank()) append("Bank: ${payload.bankDetails}")
            if (payload.cropTypes.isNotEmpty()) {
                if (isNotEmpty()) append(" | ")
                append("Crops: ${payload.cropTypes.joinToString(",")}")
            }
            if (payload.landAcres > 0) {
                if (isNotEmpty()) append(" | ")
                append("Acres: ${payload.landAcres}")
            }
        }.ifBlank { null }

        return when (operation.operationType) {
            SyncOperationType.CREATE -> executeApi {
                val response = farmerApi.createFarmer(
                    idempotencyKey = operation.idempotencyKey,
                    request = FarmerDtos.CreateFarmerRequest(
                        fullName = payload.name,
                        phonePrimary = payload.phone,
                        villageId = payload.villageId.ifBlank { payload.village },
                        notes = notes,
                    ),
                )
                farmerDao.upsert(response.data.toEntity(localId = operation.entityId))
                response.data
            }

            SyncOperationType.UPDATE -> executeApi {
                val targetId = serverId ?: farmerDao.getById(operation.entityId)?.serverId ?: operation.entityId
                val response = farmerApi.updateFarmer(
                    id = targetId,
                    idempotencyKey = operation.idempotencyKey,
                    request = FarmerDtos.UpdateFarmerRequest(
                        fullName = payload.name,
                        phonePrimary = payload.phone,
                        villageId = payload.villageId.ifBlank { null },
                        notes = notes,
                    ),
                )
                farmerDao.upsert(response.data.toEntity(localId = operation.entityId))
                response.data
            }

            SyncOperationType.DELETE -> {
                farmerDao.softDelete(operation.entityId, SyncStatus.SYNCED)
                SyncHandlerResult.Success()
            }
        }
    }

    override suspend fun fetchRemote(entityId: String): RemoteEntitySnapshot? {
        return runCatching {
            val remoteId = farmerDao.getById(entityId)?.serverId ?: entityId.removePrefix("local_")
            val dto = farmerApi.getFarmer(remoteId).data
            RemoteEntitySnapshot(
                entityId = dto.id,
                updatedAt = dto.updatedAt,
                payloadJson = json.encodeToString(FarmerDtos.FarmerDto.serializer(), dto),
            )
        }.getOrNull()
    }
}
