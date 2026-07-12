package com.krishifarms.mobile.feature.devices.data

import com.google.firebase.messaging.FirebaseMessaging
import com.krishifarms.mobile.BuildConfig
import com.krishifarms.mobile.core.network.DeviceIdStore
import com.krishifarms.mobile.core.network.NetworkResult
import com.krishifarms.mobile.core.network.safeApiCall
import com.krishifarms.mobile.feature.auth.data.local.TokenStorage
import com.krishifarms.mobile.feature.devices.data.dto.PushTokenDeleteRequest
import com.krishifarms.mobile.feature.devices.data.dto.PushTokenRegisterRequest
import com.krishifarms.mobile.feature.devices.data.remote.DevicesApi
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PushTokenRegistrar @Inject constructor(
    private val devicesApi: DevicesApi,
    private val deviceIdStore: DeviceIdStore,
    private val tokenStorage: TokenStorage,
) {
    @Volatile
    private var lastRegisteredToken: String? = null

    suspend fun registerCurrentToken(): Boolean {
        if (!tokenStorage.hasValidSession()) return false
        return try {
            val fcmToken = FirebaseMessaging.getInstance().token.await()
            registerToken(fcmToken)
        } catch (_: Exception) {
            false
        }
    }

    suspend fun registerToken(fcmToken: String): Boolean {
        if (!tokenStorage.hasValidSession()) return false
        if (fcmToken.isBlank()) return false

        val result = safeApiCall {
            devicesApi.registerPushToken(
                PushTokenRegisterRequest(
                    fcmToken = fcmToken,
                    platform = "android",
                    appVersion = BuildConfig.VERSION_NAME,
                    deviceId = deviceIdStore.getDeviceId(),
                ),
            )
        }
        return when (result) {
            is NetworkResult.Success -> {
                lastRegisteredToken = fcmToken
                true
            }
            is NetworkResult.Error -> false
        }
    }

    suspend fun revokeCurrentToken() {
        val fcmToken = lastRegisteredToken ?: runCatching {
            FirebaseMessaging.getInstance().token.await()
        }.getOrNull()

        safeApiCall {
            devicesApi.revokePushToken(
                PushTokenDeleteRequest(
                    fcmToken = fcmToken,
                    deviceId = deviceIdStore.getDeviceId(),
                ),
            )
        }
        lastRegisteredToken = null
    }
}
