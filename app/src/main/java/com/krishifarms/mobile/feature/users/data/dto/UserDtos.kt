package com.krishifarms.mobile.feature.users.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserSelfUpdateRequest(
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("preferred_locale") val preferredLocale: String? = null,
)

@Serializable
data class UserSelfUpdateResponse(
    val id: String,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("preferred_locale") val preferredLocale: String? = null,
)

@Serializable
data class SessionDto(
    val id: String,
    @SerialName("device_id") val deviceId: String? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("expires_at") val expiresAt: String? = null,
)

@Serializable
data class SessionListResponse(
    val items: List<SessionDto> = emptyList(),
)
