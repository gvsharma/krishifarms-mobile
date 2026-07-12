package com.krishifarms.mobile.feature.procurement.data.remote

import com.krishifarms.mobile.core.network.ApiResponse
import com.krishifarms.mobile.feature.procurement.data.remote.dto.CreateProcurementRequest
import com.krishifarms.mobile.feature.procurement.data.remote.dto.CropTypeListData
import com.krishifarms.mobile.feature.procurement.data.remote.dto.FarmerListData
import com.krishifarms.mobile.feature.procurement.data.remote.dto.ProcurementDto
import com.krishifarms.mobile.feature.procurement.data.remote.dto.ProcurementListData
import com.krishifarms.mobile.feature.procurement.data.remote.dto.ReasonRequest
import com.krishifarms.mobile.feature.procurement.data.remote.dto.WeighmentRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ProcurementApi {
    @GET("procurements")
    suspend fun getProcurements(
        @Query("page") page: Int,
        @Query("page_size") pageSize: Int,
    ): ApiResponse<ProcurementListData>

    @GET("procurements/{id}")
    suspend fun getProcurementById(
        @Path("id") id: String,
        @Query("procurement_date") procurementDate: String,
    ): ApiResponse<ProcurementDto>

    @POST("procurements")
    suspend fun createProcurement(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: CreateProcurementRequest,
    ): ApiResponse<ProcurementDto>

    @POST("procurements/{id}/submit")
    suspend fun submitProcurement(
        @Path("id") id: String,
        @Query("procurement_date") procurementDate: String,
    ): ApiResponse<ProcurementDto>

    @POST("procurements/{id}/weighment")
    suspend fun recordWeighment(
        @Path("id") id: String,
        @Query("procurement_date") procurementDate: String,
        @Body request: WeighmentRequest,
    ): ApiResponse<ProcurementDto>

    @POST("procurements/{id}/apply-price")
    suspend fun applyPrice(
        @Path("id") id: String,
        @Query("procurement_date") procurementDate: String,
    ): ApiResponse<ProcurementDto>

    @POST("procurements/{id}/confirm")
    suspend fun confirmProcurement(
        @Path("id") id: String,
        @Query("procurement_date") procurementDate: String,
    ): ApiResponse<ProcurementDto>

    @POST("procurements/{id}/cancel")
    suspend fun cancelProcurement(
        @Path("id") id: String,
        @Query("procurement_date") procurementDate: String,
        @Body request: ReasonRequest,
    ): ApiResponse<ProcurementDto>

    @POST("procurements/{id}/reverse")
    suspend fun reverseProcurement(
        @Path("id") id: String,
        @Query("procurement_date") procurementDate: String,
        @Body request: ReasonRequest,
    ): ApiResponse<ProcurementDto>

    @GET("farmers")
    suspend fun getFarmers(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
    ): ApiResponse<FarmerListData>

    @GET("crop-types")
    suspend fun getCropTypes(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 50,
    ): ApiResponse<CropTypeListData>
}
