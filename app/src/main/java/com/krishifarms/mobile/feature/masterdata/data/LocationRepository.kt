package com.krishifarms.mobile.feature.masterdata.data

import com.krishifarms.mobile.core.locale.LocalizedNames
import com.krishifarms.mobile.core.network.NetworkResult
import com.krishifarms.mobile.core.network.safeApiCall
import com.krishifarms.mobile.core.ui.components.LocationOption
import com.krishifarms.mobile.feature.admin.data.remote.AdminApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationRepository @Inject constructor(
    private val adminApi: AdminApi,
) {
    suspend fun listDistricts(): Result<List<LocationOption>> =
        when (val result = safeApiCall { adminApi.listDistricts(pageSize = 100) }) {
            is NetworkResult.Success ->
                Result.success(
                    result.data.data.items.map {
                        LocationOption(it.id, LocalizedNames.pick(it.name, it.nameTe))
                    },
                )
            is NetworkResult.Error ->
                Result.failure(IllegalStateException(result.message))
        }

    suspend fun listMandals(districtId: String): Result<List<LocationOption>> =
        when (
            val result = safeApiCall {
                adminApi.listMandals(pageSize = 100, districtId = districtId)
            }
        ) {
            is NetworkResult.Success ->
                Result.success(
                    result.data.data.items.map {
                        LocationOption(it.id, LocalizedNames.pick(it.name, it.nameTe))
                    },
                )
            is NetworkResult.Error ->
                Result.failure(IllegalStateException(result.message))
        }

    suspend fun listVillages(mandalId: String): Result<List<LocationOption>> =
        when (
            val result = safeApiCall {
                adminApi.listVillages(pageSize = 100, mandalId = mandalId)
            }
        ) {
            is NetworkResult.Success ->
                Result.success(
                    result.data.data.items.map {
                        LocationOption(it.id, LocalizedNames.pick(it.name, it.nameTe))
                    },
                )
            is NetworkResult.Error ->
                Result.failure(IllegalStateException(result.message))
        }
}
