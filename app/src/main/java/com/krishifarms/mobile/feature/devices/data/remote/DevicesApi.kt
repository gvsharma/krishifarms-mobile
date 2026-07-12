package com.krishifarms.mobile.feature.devices.data.remote

import com.krishifarms.mobile.core.network.ApiResponse
import com.krishifarms.mobile.feature.devices.data.dto.PushTokenDeleteRequest
import com.krishifarms.mobile.feature.devices.data.dto.PushTokenRegisterRequest
import com.krishifarms.mobile.feature.devices.data.dto.PushTokenResponse
import retrofit2.http.Body
import retrofit2.http.HTTP
import retrofit2.http.POST

interface DevicesApi {

    @POST("devices/push-tokens")
    suspend fun registerPushToken(
        @Body request: PushTokenRegisterRequest,
    ): ApiResponse<PushTokenResponse>

    @HTTP(method = "DELETE", path = "devices/push-tokens", hasBody = true)
    suspend fun revokePushToken(
        @Body request: PushTokenDeleteRequest,
    ): ApiResponse<Map<String, String>>
}
