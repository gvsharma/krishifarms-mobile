package com.krishifarms.mobile.feature.fieldservices.data.repository

import com.krishifarms.mobile.core.common.DispatcherProvider
import com.krishifarms.mobile.core.common.IdGenerator
import com.krishifarms.mobile.core.network.NetworkResult
import com.krishifarms.mobile.core.network.safeApiCall
import com.krishifarms.mobile.feature.fieldservices.data.remote.FieldServiceApi
import com.krishifarms.mobile.feature.fieldservices.data.remote.dto.CreateFieldServiceRequest
import com.krishifarms.mobile.feature.fieldservices.data.remote.dto.FieldServiceDto
import com.krishifarms.mobile.feature.fieldservices.data.remote.dto.FieldServiceFarmerOption
import com.krishifarms.mobile.feature.fieldservices.domain.model.FieldServiceRecord
import com.krishifarms.mobile.feature.fieldservices.domain.repository.CreateFieldServiceInput
import com.krishifarms.mobile.feature.fieldservices.domain.repository.FieldServiceRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FieldServiceRepositoryImpl @Inject constructor(
    private val api: FieldServiceApi,
    private val dispatchers: DispatcherProvider,
) : FieldServiceRepository {

    override suspend fun listRecords(serviceCategory: String?): Result<List<FieldServiceRecord>> =
        withContext(dispatchers.io) {
            when (
                val result = safeApiCall {
                    api.listFieldServices(page = 1, pageSize = 50, serviceCategory = serviceCategory)
                }
            ) {
                is NetworkResult.Success ->
                    Result.success(result.data.data.items.map { it.toDomain() })
                is NetworkResult.Error ->
                    Result.failure(IllegalStateException(result.message))
            }
        }

    override suspend fun createRecord(input: CreateFieldServiceInput): Result<FieldServiceRecord> =
        withContext(dispatchers.io) {
            val total = input.totalAmount.ifBlank { "0" }
            val advance = "0"
            when (
                val result = safeApiCall {
                    api.createFieldService(
                        idempotencyKey = IdGenerator.newLocalId(),
                        request = CreateFieldServiceRequest(
                            serviceCategory = input.serviceCategory,
                            serviceDate = input.serviceDate,
                            farmerId = input.farmerId,
                            vehicleTypeId = input.vehicleTypeId,
                            location = input.location,
                            hours = input.hours,
                            dieselAmount = input.dieselAmount.ifBlank { "0" },
                            advanceAmount = advance,
                            totalAmount = total,
                            pendingAmount = total,
                            comments = input.comments,
                        ),
                    )
                }
            ) {
                is NetworkResult.Success ->
                    Result.success(result.data.data.toDomain())
                is NetworkResult.Error ->
                    Result.failure(IllegalStateException(result.message))
            }
        }

    override suspend fun listFarmers(): Result<List<FieldServiceFarmerOption>> =
        withContext(dispatchers.io) {
            when (val result = safeApiCall { api.listFarmers() }) {
                is NetworkResult.Success -> Result.success(result.data.data.items)
                is NetworkResult.Error -> Result.failure(IllegalStateException(result.message))
            }
        }
}

private fun FieldServiceDto.toDomain() = FieldServiceRecord(
    id = id,
    recordNumber = recordNumber,
    serviceCategory = serviceCategory,
    farmerName = farmerName,
    serviceDate = serviceDate,
    location = location,
    hours = hours,
    dieselAmount = dieselAmount,
    totalAmount = totalAmount,
    status = status,
    comments = comments,
)
