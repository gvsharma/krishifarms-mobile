package com.krishifarms.mobile.feature.fieldservices.data.remote

import com.krishifarms.mobile.core.network.ApiResponse
import com.krishifarms.mobile.feature.fieldservices.data.remote.dto.CreateFieldServiceRequest
import com.krishifarms.mobile.feature.fieldservices.data.remote.dto.FieldServiceDto
import com.krishifarms.mobile.feature.fieldservices.data.remote.dto.FieldServiceFarmerListData
import com.krishifarms.mobile.feature.fieldservices.data.remote.dto.FieldServiceListData
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface FieldServiceApi {
    @GET("field-services")
    suspend fun listFieldServices(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 50,
        @Query("service_category") serviceCategory: String? = null,
    ): ApiResponse<FieldServiceListData>

    @POST("field-services")
    suspend fun createFieldService(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: CreateFieldServiceRequest,
    ): ApiResponse<FieldServiceDto>

    @GET("farmers")
    suspend fun listFarmers(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
    ): ApiResponse<FieldServiceFarmerListData>
}
