package com.krishifarms.mobile.feature.admin.domain.repository

import com.krishifarms.mobile.core.network.NetworkResult
import com.krishifarms.mobile.feature.admin.data.dto.*
import com.krishifarms.mobile.feature.admin.domain.AdminCatalogType

data class CatalogListRow(
    val id: String,
    val title: String,
    val subtitle: String? = null,
)

interface AdminRepository {
    suspend fun listCatalog(type: AdminCatalogType): NetworkResult<List<CatalogListRow>>
    suspend fun createCropType(request: CropTypeWriteRequest): NetworkResult<CropTypeDto>
    suspend fun updateCropType(id: String, request: CropTypeWriteRequest): NetworkResult<CropTypeDto>
    suspend fun deleteCropType(id: String): NetworkResult<Unit>
    suspend fun createVehicleType(request: VehicleTypeWriteRequest): NetworkResult<VehicleTypeDto>
    suspend fun updateVehicleType(id: String, request: VehicleTypeWriteRequest): NetworkResult<VehicleTypeDto>
    suspend fun deleteVehicleType(id: String): NetworkResult<Unit>
    suspend fun createActivityType(request: ActivityTypeWriteRequest): NetworkResult<ActivityTypeDto>
    suspend fun updateActivityType(id: String, request: ActivityTypeWriteRequest): NetworkResult<ActivityTypeDto>
    suspend fun deleteActivityType(id: String): NetworkResult<Unit>
    suspend fun createBuyer(request: BuyerWriteRequest): NetworkResult<BuyerDto>
    suspend fun updateBuyer(id: String, request: BuyerWriteRequest): NetworkResult<BuyerDto>
    suspend fun deleteBuyer(id: String): NetworkResult<Unit>
    suspend fun createAgent(request: FieldAgentWriteRequest): NetworkResult<FieldAgentDto>
    suspend fun updateAgent(id: String, request: FieldAgentWriteRequest): NetworkResult<FieldAgentDto>
    suspend fun deleteAgent(id: String): NetworkResult<Unit>
    suspend fun createExpenseCategory(request: ExpenseCategoryWriteRequest): NetworkResult<ExpenseCategoryDto>
    suspend fun updateExpenseCategory(id: String, request: ExpenseCategoryWriteRequest): NetworkResult<ExpenseCategoryDto>
    suspend fun deleteExpenseCategory(id: String): NetworkResult<Unit>
    suspend fun createPaymentMode(request: PaymentModeWriteRequest): NetworkResult<PaymentModeDto>
    suspend fun updatePaymentMode(id: String, request: PaymentModeWriteRequest): NetworkResult<PaymentModeDto>
    suspend fun deletePaymentMode(id: String): NetworkResult<Unit>
    suspend fun listUsers(): NetworkResult<List<AdminUserDto>>
    suspend fun listRoles(): NetworkResult<List<RoleDto>>
    suspend fun createUser(request: AdminUserCreateRequest): NetworkResult<AdminUserDto>
    suspend fun updateUser(id: String, request: AdminUserUpdateRequest): NetworkResult<AdminUserDto>
    suspend fun deleteUser(id: String): NetworkResult<Unit>
}
