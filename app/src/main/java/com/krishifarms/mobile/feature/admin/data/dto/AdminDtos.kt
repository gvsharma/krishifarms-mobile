package com.krishifarms.mobile.feature.admin.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PaginatedResponse<T>(
    val items: List<T> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    @SerialName("page_size") val pageSize: Int = 20,
)

@Serializable
data class CropTypeDto(
    val id: String,
    val name: String,
    val code: String,
    @SerialName("name_te") val nameTe: String? = null,
    @SerialName("default_moisture_pct") val defaultMoisturePct: Double? = null,
    @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
data class VehicleTypeDto(
    val id: String,
    val name: String,
    val code: String,
    @SerialName("name_te") val nameTe: String? = null,
    @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
data class ActivityTypeDto(
    val id: String,
    val name: String,
    val code: String,
    @SerialName("name_te") val nameTe: String? = null,
    @SerialName("service_category") val serviceCategory: String? = null,
    @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
data class BuyerDto(
    val id: String,
    val name: String,
    @SerialName("name_te") val nameTe: String? = null,
    val phone: String? = null,
    @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
data class FieldAgentDto(
    val id: String,
    val name: String,
    @SerialName("name_te") val nameTe: String? = null,
    val phone: String? = null,
    @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
data class DistrictDto(
    val id: String,
    val name: String,
    @SerialName("name_te") val nameTe: String? = null,
    val state: String? = null,
)

@Serializable
data class MandalDto(
    val id: String,
    val name: String,
    @SerialName("name_te") val nameTe: String? = null,
    @SerialName("district_id") val districtId: String,
)

@Serializable
data class VillageDto(
    val id: String,
    val name: String,
    @SerialName("name_te") val nameTe: String? = null,
    val mandal: String? = null,
    val district: String? = null,
    @SerialName("district_id") val districtId: String? = null,
    @SerialName("mandal_id") val mandalId: String? = null,
)

@Serializable
data class ExpenseCategoryDto(
    val id: String,
    val name: String,
    @SerialName("name_te") val nameTe: String? = null,
    val type: String? = null,
)

@Serializable
data class PaymentModeDto(
    val id: String,
    val code: String,
    val name: String,
    @SerialName("name_te") val nameTe: String? = null,
    @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
data class RoleDto(
    val id: String,
    val code: String,
    val name: String,
    @SerialName("name_te") val nameTe: String? = null,
)

@Serializable
data class AdminUserDto(
    val id: String,
    @SerialName("full_name") val fullName: String,
    val email: String? = null,
    val phone: String? = null,
    @SerialName("is_active") val isActive: Boolean = true,
    val role: RoleDto,
    @SerialName("preferred_locale") val preferredLocale: String = "en",
)

@Serializable
data class CropTypeWriteRequest(
    val name: String,
    val code: String? = null,
    @SerialName("default_moisture_pct") val defaultMoisturePct: Double? = null,
    @SerialName("is_active") val isActive: Boolean? = null,
)

@Serializable
data class VehicleTypeWriteRequest(
    val name: String,
    val code: String? = null,
    @SerialName("name_te") val nameTe: String? = null,
    @SerialName("is_active") val isActive: Boolean? = null,
)

@Serializable
data class ActivityTypeWriteRequest(
    val name: String,
    val code: String? = null,
    @SerialName("name_te") val nameTe: String? = null,
    @SerialName("service_category") val serviceCategory: String? = null,
    @SerialName("is_active") val isActive: Boolean? = null,
)

@Serializable
data class BuyerWriteRequest(
    val name: String,
    val phone: String? = null,
    @SerialName("is_active") val isActive: Boolean? = null,
)

@Serializable
data class FieldAgentWriteRequest(
    val name: String,
    val phone: String? = null,
    @SerialName("is_active") val isActive: Boolean? = null,
)

@Serializable
data class ExpenseCategoryWriteRequest(
    val name: String,
    val type: String? = null,
)

@Serializable
data class PaymentModeWriteRequest(
    val code: String? = null,
    val name: String,
    @SerialName("name_te") val nameTe: String? = null,
    @SerialName("is_active") val isActive: Boolean? = null,
)

@Serializable
data class AdminUserCreateRequest(
    @SerialName("full_name") val fullName: String,
    @SerialName("role_id") val roleId: String,
    val email: String? = null,
    val phone: String? = null,
    val password: String? = null,
    @SerialName("preferred_locale") val preferredLocale: String = "en",
)

@Serializable
data class AdminUserUpdateRequest(
    @SerialName("full_name") val fullName: String? = null,
    val phone: String? = null,
    @SerialName("role_id") val roleId: String? = null,
    @SerialName("preferred_locale") val preferredLocale: String? = null,
    @SerialName("is_active") val isActive: Boolean? = null,
    val password: String? = null,
)
