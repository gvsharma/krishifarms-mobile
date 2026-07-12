package com.krishifarms.mobile.feature.devices.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PushTokenRegisterRequest(
    @SerialName("fcm_token") val fcmToken: String,
    val platform: String = "android",
    @SerialName("app_version") val appVersion: String? = null,
    @SerialName("device_id") val deviceId: String? = null,
)

@Serializable
data class PushTokenDeleteRequest(
    @SerialName("fcm_token") val fcmToken: String? = null,
    @SerialName("device_id") val deviceId: String? = null,
)

@Serializable
data class PushTokenResponse(
    val id: String,
    @SerialName("device_id") val deviceId: String,
    val platform: String,
    @SerialName("app_version") val appVersion: String? = null,
    @SerialName("last_seen_at") val lastSeenAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)
