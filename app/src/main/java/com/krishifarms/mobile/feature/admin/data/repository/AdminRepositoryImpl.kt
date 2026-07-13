package com.krishifarms.mobile.feature.admin.data.repository

import com.krishifarms.mobile.core.locale.LocalizedNames
import com.krishifarms.mobile.core.network.NetworkResult
import com.krishifarms.mobile.core.network.safeApiCall
import com.krishifarms.mobile.feature.admin.data.dto.*
import com.krishifarms.mobile.feature.admin.data.remote.AdminApi
import com.krishifarms.mobile.feature.admin.domain.AdminCatalogType
import com.krishifarms.mobile.feature.admin.domain.repository.AdminRepository
import com.krishifarms.mobile.feature.admin.domain.repository.CatalogListRow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdminRepositoryImpl @Inject constructor(
    private val adminApi: AdminApi,
) : AdminRepository {

    override suspend fun listCatalog(type: AdminCatalogType): NetworkResult<List<CatalogListRow>> =
        safeApiCall {
            when (type) {
                AdminCatalogType.CROP_TYPES ->
                    adminApi.listCropTypes().data.items.map {
                        CatalogListRow(it.id, LocalizedNames.pick(it.name, it.nameTe), it.code)
                    }
                AdminCatalogType.VEHICLE_TYPES ->
                    adminApi.listVehicleTypes().data.items.map {
                        CatalogListRow(it.id, LocalizedNames.pick(it.name, it.nameTe), it.code)
                    }
                AdminCatalogType.ACTIVITY_TYPES ->
                    adminApi.listActivityTypes().data.items.map {
                        CatalogListRow(
                            it.id,
                            LocalizedNames.pick(it.name, it.nameTe),
                            it.code ?: it.serviceCategory,
                        )
                    }
                AdminCatalogType.BUYERS ->
                    adminApi.listBuyers().data.items.map {
                        CatalogListRow(it.id, LocalizedNames.pick(it.name, it.nameTe), it.phone)
                    }
                AdminCatalogType.AGENTS ->
                    adminApi.listAgents().data.items.map {
                        CatalogListRow(it.id, LocalizedNames.pick(it.name, it.nameTe), it.phone)
                    }
                AdminCatalogType.VILLAGES ->
                    adminApi.listVillages().data.items.map {
                        CatalogListRow(
                            it.id,
                            LocalizedNames.pick(it.name, it.nameTe),
                            listOfNotNull(it.mandal, it.district).joinToString(", "),
                        )
                    }
                AdminCatalogType.EXPENSE_CATEGORIES ->
                    adminApi.listExpenseCategories().data.items.map {
                        CatalogListRow(it.id, LocalizedNames.pick(it.name, it.nameTe), it.type)
                    }
                AdminCatalogType.PAYMENT_MODES ->
                    adminApi.listPaymentModes().data.items.map {
                        CatalogListRow(it.id, LocalizedNames.pick(it.name, it.nameTe), it.code)
                    }
            }
        }

    override suspend fun createCropType(request: CropTypeWriteRequest) =
        safeApiCall { adminApi.createCropType(request).data }

    override suspend fun updateCropType(id: String, request: CropTypeWriteRequest) =
        safeApiCall { adminApi.updateCropType(id, request).data }

    override suspend fun deleteCropType(id: String) =
        safeApiCall { adminApi.deleteCropType(id); Unit }

    override suspend fun createVehicleType(request: VehicleTypeWriteRequest) =
        safeApiCall { adminApi.createVehicleType(request).data }

    override suspend fun updateVehicleType(id: String, request: VehicleTypeWriteRequest) =
        safeApiCall { adminApi.updateVehicleType(id, request).data }

    override suspend fun deleteVehicleType(id: String) =
        safeApiCall { adminApi.deleteVehicleType(id); Unit }

    override suspend fun createActivityType(request: ActivityTypeWriteRequest) =
        safeApiCall { adminApi.createActivityType(request).data }

    override suspend fun updateActivityType(id: String, request: ActivityTypeWriteRequest) =
        safeApiCall { adminApi.updateActivityType(id, request).data }

    override suspend fun deleteActivityType(id: String) =
        safeApiCall { adminApi.deleteActivityType(id); Unit }

    override suspend fun createBuyer(request: BuyerWriteRequest) =
        safeApiCall { adminApi.createBuyer(request).data }

    override suspend fun updateBuyer(id: String, request: BuyerWriteRequest) =
        safeApiCall { adminApi.updateBuyer(id, request).data }

    override suspend fun deleteBuyer(id: String) =
        safeApiCall { adminApi.deleteBuyer(id); Unit }

    override suspend fun createAgent(request: FieldAgentWriteRequest) =
        safeApiCall { adminApi.createAgent(request).data }

    override suspend fun updateAgent(id: String, request: FieldAgentWriteRequest) =
        safeApiCall { adminApi.updateAgent(id, request).data }

    override suspend fun deleteAgent(id: String) =
        safeApiCall { adminApi.deleteAgent(id); Unit }

    override suspend fun createExpenseCategory(request: ExpenseCategoryWriteRequest) =
        safeApiCall { adminApi.createExpenseCategory(request).data }

    override suspend fun updateExpenseCategory(id: String, request: ExpenseCategoryWriteRequest) =
        safeApiCall { adminApi.updateExpenseCategory(id, request).data }

    override suspend fun deleteExpenseCategory(id: String) =
        safeApiCall { adminApi.deleteExpenseCategory(id); Unit }

    override suspend fun createPaymentMode(request: PaymentModeWriteRequest) =
        safeApiCall { adminApi.createPaymentMode(request).data }

    override suspend fun updatePaymentMode(id: String, request: PaymentModeWriteRequest) =
        safeApiCall { adminApi.updatePaymentMode(id, request).data }

    override suspend fun deletePaymentMode(id: String) =
        safeApiCall { adminApi.deletePaymentMode(id); Unit }

    override suspend fun listUsers(): NetworkResult<List<AdminUserDto>> =
        safeApiCall { adminApi.listUsers().data.items }

    override suspend fun listRoles(): NetworkResult<List<RoleDto>> =
        safeApiCall { adminApi.listRoles().data }

    override suspend fun createUser(request: AdminUserCreateRequest) =
        safeApiCall { adminApi.createUser(request).data }

    override suspend fun updateUser(id: String, request: AdminUserUpdateRequest) =
        safeApiCall { adminApi.updateUser(id, request).data }

    override suspend fun deleteUser(id: String) =
        safeApiCall { adminApi.deleteUser(id); Unit }
}
