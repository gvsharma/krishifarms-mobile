package com.krishifarms.mobile.feature.admin.data.remote

import com.krishifarms.mobile.core.network.ApiResponse
import com.krishifarms.mobile.feature.admin.data.dto.*
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface AdminApi {

    @GET("crop-types")
    suspend fun listCropTypes(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
    ): ApiResponse<PaginatedResponse<CropTypeDto>>

    @POST("crop-types")
    suspend fun createCropType(@Body body: CropTypeWriteRequest): ApiResponse<CropTypeDto>

    @PATCH("crop-types/{id}")
    suspend fun updateCropType(
        @Path("id") id: String,
        @Body body: CropTypeWriteRequest,
    ): ApiResponse<CropTypeDto>

    @DELETE("crop-types/{id}")
    suspend fun deleteCropType(@Path("id") id: String): ApiResponse<Map<String, String>>

    @GET("vehicle-types")
    suspend fun listVehicleTypes(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
    ): ApiResponse<PaginatedResponse<VehicleTypeDto>>

    @POST("vehicle-types")
    suspend fun createVehicleType(@Body body: VehicleTypeWriteRequest): ApiResponse<VehicleTypeDto>

    @PATCH("vehicle-types/{id}")
    suspend fun updateVehicleType(
        @Path("id") id: String,
        @Body body: VehicleTypeWriteRequest,
    ): ApiResponse<VehicleTypeDto>

    @DELETE("vehicle-types/{id}")
    suspend fun deleteVehicleType(@Path("id") id: String): ApiResponse<Map<String, String>>

    @GET("activity-types")
    suspend fun listActivityTypes(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
    ): ApiResponse<PaginatedResponse<ActivityTypeDto>>

    @POST("activity-types")
    suspend fun createActivityType(@Body body: ActivityTypeWriteRequest): ApiResponse<ActivityTypeDto>

    @PATCH("activity-types/{id}")
    suspend fun updateActivityType(
        @Path("id") id: String,
        @Body body: ActivityTypeWriteRequest,
    ): ApiResponse<ActivityTypeDto>

    @DELETE("activity-types/{id}")
    suspend fun deleteActivityType(@Path("id") id: String): ApiResponse<Map<String, String>>

    @GET("buyers")
    suspend fun listBuyers(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
    ): ApiResponse<PaginatedResponse<BuyerDto>>

    @POST("buyers")
    suspend fun createBuyer(@Body body: BuyerWriteRequest): ApiResponse<BuyerDto>

    @PATCH("buyers/{id}")
    suspend fun updateBuyer(
        @Path("id") id: String,
        @Body body: BuyerWriteRequest,
    ): ApiResponse<BuyerDto>

    @DELETE("buyers/{id}")
    suspend fun deleteBuyer(@Path("id") id: String): ApiResponse<Map<String, String>>

    @GET("agents")
    suspend fun listAgents(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
    ): ApiResponse<PaginatedResponse<FieldAgentDto>>

    @POST("agents")
    suspend fun createAgent(@Body body: FieldAgentWriteRequest): ApiResponse<FieldAgentDto>

    @PATCH("agents/{id}")
    suspend fun updateAgent(
        @Path("id") id: String,
        @Body body: FieldAgentWriteRequest,
    ): ApiResponse<FieldAgentDto>

    @DELETE("agents/{id}")
    suspend fun deleteAgent(@Path("id") id: String): ApiResponse<Map<String, String>>

    @GET("districts")
    suspend fun listDistricts(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
        @Query("q") q: String? = null,
    ): ApiResponse<PaginatedResponse<DistrictDto>>

    @GET("mandals")
    suspend fun listMandals(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
        @Query("district_id") districtId: String? = null,
        @Query("q") q: String? = null,
    ): ApiResponse<PaginatedResponse<MandalDto>>

    @GET("villages")
    suspend fun listVillages(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
        @Query("district_id") districtId: String? = null,
        @Query("mandal_id") mandalId: String? = null,
        @Query("q") q: String? = null,
    ): ApiResponse<PaginatedResponse<VillageDto>>

    @GET("expense-categories")
    suspend fun listExpenseCategories(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
    ): ApiResponse<PaginatedResponse<ExpenseCategoryDto>>

    @POST("expense-categories")
    suspend fun createExpenseCategory(@Body body: ExpenseCategoryWriteRequest): ApiResponse<ExpenseCategoryDto>

    @PATCH("expense-categories/{id}")
    suspend fun updateExpenseCategory(
        @Path("id") id: String,
        @Body body: ExpenseCategoryWriteRequest,
    ): ApiResponse<ExpenseCategoryDto>

    @DELETE("expense-categories/{id}")
    suspend fun deleteExpenseCategory(@Path("id") id: String): ApiResponse<Map<String, String>>

    @GET("payment-modes")
    suspend fun listPaymentModes(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
    ): ApiResponse<PaginatedResponse<PaymentModeDto>>

    @POST("payment-modes")
    suspend fun createPaymentMode(@Body body: PaymentModeWriteRequest): ApiResponse<PaymentModeDto>

    @PATCH("payment-modes/{id}")
    suspend fun updatePaymentMode(
        @Path("id") id: String,
        @Body body: PaymentModeWriteRequest,
    ): ApiResponse<PaymentModeDto>

    @DELETE("payment-modes/{id}")
    suspend fun deletePaymentMode(@Path("id") id: String): ApiResponse<Map<String, String>>

    @GET("users")
    suspend fun listUsers(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 100,
    ): ApiResponse<PaginatedResponse<AdminUserDto>>

    @POST("users")
    suspend fun createUser(@Body body: AdminUserCreateRequest): ApiResponse<AdminUserDto>

    @PATCH("users/{id}")
    suspend fun updateUser(
        @Path("id") id: String,
        @Body body: AdminUserUpdateRequest,
    ): ApiResponse<AdminUserDto>

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: String): ApiResponse<Map<String, String>>

    @GET("roles")
    suspend fun listRoles(): ApiResponse<List<RoleDto>>
}
