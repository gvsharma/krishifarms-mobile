package com.krishifarms.mobile.feature.procurement.data.repository

import com.krishifarms.mobile.core.common.DispatcherProvider
import com.krishifarms.mobile.core.common.IdGenerator
import com.krishifarms.mobile.core.common.NetworkMonitor
import com.krishifarms.mobile.core.common.SyncStatus
import com.krishifarms.mobile.core.locale.LocalizedNames
import com.krishifarms.mobile.core.database.dao.FarmerDao
import com.krishifarms.mobile.core.database.dao.ProcurementDao
import com.krishifarms.mobile.core.database.entity.ProcurementEntity
import com.krishifarms.mobile.core.database.entity.SyncMetadata
import com.krishifarms.mobile.core.network.safeApiCall
import com.krishifarms.mobile.core.sync.OfflineSyncEngine
import com.krishifarms.mobile.core.sync.domain.SyncEntityType
import com.krishifarms.mobile.core.sync.domain.SyncOperationType
import com.krishifarms.mobile.feature.procurement.data.mapper.toDomain
import com.krishifarms.mobile.feature.procurement.data.mapper.toEntity
import com.krishifarms.mobile.feature.admin.data.remote.AdminApi
import com.krishifarms.mobile.feature.procurement.data.remote.ProcurementApi
import com.krishifarms.mobile.feature.procurement.data.remote.dto.CreateProcurementRequest
import com.krishifarms.mobile.feature.procurement.data.remote.dto.ReasonRequest
import com.krishifarms.mobile.feature.procurement.data.remote.dto.WeighmentRequest
import com.krishifarms.mobile.feature.procurement.domain.model.BuyerOption
import com.krishifarms.mobile.feature.procurement.domain.model.CropTypeOption
import com.krishifarms.mobile.feature.procurement.domain.model.FarmerOption
import com.krishifarms.mobile.feature.procurement.domain.model.Procurement
import com.krishifarms.mobile.feature.procurement.domain.repository.CreateProcurementInput
import com.krishifarms.mobile.feature.procurement.domain.repository.ProcurementReferenceData
import com.krishifarms.mobile.feature.procurement.domain.repository.ProcurementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProcurementRepositoryImpl @Inject constructor(
    private val procurementDao: ProcurementDao,
    private val farmerDao: FarmerDao,
    private val procurementApi: ProcurementApi,
    private val adminApi: AdminApi,
    private val networkMonitor: NetworkMonitor,
    private val dispatchers: DispatcherProvider,
    private val offlineSyncEngine: OfflineSyncEngine,
    private val json: Json,
) : ProcurementRepository {

    private val referenceFarmers = MutableStateFlow<List<FarmerOption>>(emptyList())

    override fun observeProcurements(): Flow<List<Procurement>> =
        procurementDao.observeAllWithFarmer().map { list -> list.map { it.toDomain() } }

    override fun observeProcurement(id: String): Flow<Procurement?> =
        procurementDao.observeById(id).map { entity ->
            entity?.let { procurement ->
                val farmer = farmerDao.getById(procurement.farmerId)
                procurement.toDomain(
                    farmerName = farmer?.name,
                    farmerVillage = farmer?.village,
                )
            }
        }

    override fun observeFarmerOptions(): Flow<List<FarmerOption>> = referenceFarmers

    override suspend fun loadReferenceData(): Result<ProcurementReferenceData> =
        withContext(dispatchers.io) {
            runCatching {
                val farmersResult = safeApiCall { procurementApi.getFarmers() }
                val cropsResult = safeApiCall { procurementApi.getCropTypes() }
                val buyersResult = safeApiCall { adminApi.listBuyers(pageSize = 100) }

                val farmers = when (farmersResult) {
                    is com.krishifarms.mobile.core.network.NetworkResult.Success ->
                        farmersResult.data.data.items.map { dto ->
                            FarmerOption(
                                id = dto.id,
                                name = dto.fullName,
                                village = dto.villageName ?: "",
                                villageId = dto.villageId,
                            )
                        }
                    else -> referenceFarmers.value
                }

                val crops = when (cropsResult) {
                    is com.krishifarms.mobile.core.network.NetworkResult.Success ->
                        cropsResult.data.data.items
                            .filter { it.isActive }
                            .map {
                                CropTypeOption(
                                    id = it.id,
                                    name = LocalizedNames.pick(it.name, it.nameTe),
                                    defaultMoisturePct = it.defaultMoisturePct,
                                )
                            }
                    else -> emptyList()
                }

                val buyers = when (buyersResult) {
                    is com.krishifarms.mobile.core.network.NetworkResult.Success ->
                        buyersResult.data.data.items
                            .filter { it.isActive }
                            .map { BuyerOption(id = it.id, name = LocalizedNames.pick(it.name, it.nameTe)) }
                    else -> emptyList()
                }

                if (farmers.isNotEmpty()) {
                    referenceFarmers.value = farmers
                }
                ProcurementReferenceData(farmers = farmers, crops = crops, buyers = buyers)
            }
        }

    override suspend fun createProcurement(input: CreateProcurementInput): Result<String> =
        withContext(dispatchers.io) {
            runCatching {
                val localId = IdGenerator.newLocalId()
                val now = System.currentTimeMillis()
                val procurementDate = LocalDate.now().toString()
                val entity = ProcurementEntity(
                    id = localId,
                    serverId = null,
                    procurementNumber = null,
                    farmerId = input.farmerId,
                    crop = input.cropName,
                    village = input.villageName,
                    bags = input.bags,
                    weight = input.weight,
                    moisture = input.moisture,
                    rate = input.rate,
                    deductions = 0.0,
                    netAmount = 0.0,
                    status = "draft",
                    procurementDate = procurementDate,
                    localImagePath = null,
                    localBillPath = null,
                    remoteImageUrl = null,
                    remoteBillUrl = null,
                    createdAt = now,
                    sync = SyncMetadata(
                        syncStatus = SyncStatus.PENDING_CREATE,
                        localUpdatedAt = now,
                    ),
                )
                procurementDao.upsert(entity)

                val payload = CreateProcurementRequest(
                    farmerId = input.farmerServerId,
                    cropTypeId = input.cropTypeId,
                    villageId = input.villageId,
                    procurementDate = procurementDate,
                    bagCount = input.bags,
                    notes = input.notes,
                )

                offlineSyncEngine.enqueue(
                    entityType = SyncEntityType.PROCUREMENT,
                    entityId = localId,
                    operationType = SyncOperationType.CREATE,
                    payloadJson = json.encodeToString(CreateProcurementRequest.serializer(), payload),
                    idempotencyKey = localId,
                    priority = 1,
                )
                localId
            }
        }

    override suspend fun refreshFromServer() = withContext(dispatchers.io) {
        if (!networkMonitor.isOnline()) return@withContext
        var page = 1
        var totalPages = 1
        while (page <= totalPages) {
            when (val result = safeApiCall { procurementApi.getProcurements(page = page, pageSize = PAGE_SIZE) }) {
                is com.krishifarms.mobile.core.network.NetworkResult.Success -> {
                    val payload = result.data.data
                    totalPages = ((payload.total + payload.pageSize - 1) / payload.pageSize).coerceAtLeast(1)
                    payload.items.forEach { dto ->
                        val existing = procurementDao.getById(dto.id)
                        procurementDao.upsert(dto.toEntity(existing))
                    }
                    page++
                }
                is com.krishifarms.mobile.core.network.NetworkResult.Error -> break
            }
        }
    }

    override suspend fun syncPending() {
        withContext(dispatchers.io) {
            offlineSyncEngine.processQueue()
        }
    }

    override suspend fun submitProcurement(id: String): Result<Unit> =
        withContext(dispatchers.io) {
            runCatching {
                val (serverId, date, existing) = requireSynced(id)
                when (val result = safeApiCall { procurementApi.submitProcurement(serverId, date) }) {
                    is com.krishifarms.mobile.core.network.NetworkResult.Success ->
                        procurementDao.upsert(result.data.data.toEntity(existing))
                    is com.krishifarms.mobile.core.network.NetworkResult.Error ->
                        error(result.message)
                }
            }
        }

    override suspend fun recordWeighment(
        id: String,
        grossWeightKg: Double,
        tareWeightKg: Double,
        moisturePct: Double?,
        bagCount: Int?,
    ): Result<Unit> =
        withContext(dispatchers.io) {
            runCatching {
                val (serverId, date, existing) = requireSynced(id)
                when (
                    val result = safeApiCall {
                        procurementApi.recordWeighment(
                            serverId,
                            date,
                            WeighmentRequest(
                                grossWeightKg = grossWeightKg,
                                tareWeightKg = tareWeightKg,
                                moisturePct = moisturePct,
                                bagCount = bagCount,
                            ),
                        )
                    }
                ) {
                    is com.krishifarms.mobile.core.network.NetworkResult.Success ->
                        procurementDao.upsert(result.data.data.toEntity(existing))
                    is com.krishifarms.mobile.core.network.NetworkResult.Error ->
                        error(result.message)
                }
            }
        }

    override suspend fun applyPrice(id: String): Result<Unit> =
        withContext(dispatchers.io) {
            runCatching {
                val (serverId, date, existing) = requireSynced(id)
                when (val result = safeApiCall { procurementApi.applyPrice(serverId, date) }) {
                    is com.krishifarms.mobile.core.network.NetworkResult.Success ->
                        procurementDao.upsert(result.data.data.toEntity(existing))
                    is com.krishifarms.mobile.core.network.NetworkResult.Error ->
                        error(result.message)
                }
            }
        }

    override suspend fun confirmProcurement(id: String): Result<Unit> =
        withContext(dispatchers.io) {
            runCatching {
                val (serverId, date, existing) = requireSynced(id)
                when (val result = safeApiCall { procurementApi.confirmProcurement(serverId, date) }) {
                    is com.krishifarms.mobile.core.network.NetworkResult.Success ->
                        procurementDao.upsert(result.data.data.toEntity(existing))
                    is com.krishifarms.mobile.core.network.NetworkResult.Error ->
                        error(result.message)
                }
            }
        }

    override suspend fun cancelProcurement(id: String, reason: String): Result<Unit> =
        withContext(dispatchers.io) {
            runCatching {
                val (serverId, date, existing) = requireSynced(id)
                when (
                    val result = safeApiCall {
                        procurementApi.cancelProcurement(serverId, date, ReasonRequest(reason))
                    }
                ) {
                    is com.krishifarms.mobile.core.network.NetworkResult.Success ->
                        procurementDao.upsert(result.data.data.toEntity(existing))
                    is com.krishifarms.mobile.core.network.NetworkResult.Error ->
                        error(result.message)
                }
            }
        }

    override suspend fun reverseProcurement(id: String, reason: String): Result<Unit> =
        withContext(dispatchers.io) {
            runCatching {
                val (serverId, date, existing) = requireSynced(id)
                when (
                    val result = safeApiCall {
                        procurementApi.reverseProcurement(serverId, date, ReasonRequest(reason))
                    }
                ) {
                    is com.krishifarms.mobile.core.network.NetworkResult.Success ->
                        procurementDao.upsert(result.data.data.toEntity(existing))
                    is com.krishifarms.mobile.core.network.NetworkResult.Error ->
                        error(result.message)
                }
            }
        }

    private suspend fun requireSynced(id: String): Triple<String, String, ProcurementEntity> {
        val entity = procurementDao.getById(id) ?: error("Procurement not found")
        val serverId = entity.serverId ?: error("Sync procurement before workflow actions")
        val date = entity.procurementDate ?: LocalDate.now().toString()
        return Triple(serverId, date, entity)
    }

    companion object {
        private const val PAGE_SIZE = 20
    }
}
