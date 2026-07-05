package com.krishifarms.mobile.core.network

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceHeadersInterceptor @Inject constructor(
    private val deviceIdStore: DeviceIdStore,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header(HEADER_DEVICE_ID, deviceIdStore.getDeviceId())
            .header(HEADER_CLIENT_TYPE, CLIENT_TYPE_MOBILE)
            .build()
        return chain.proceed(request)
    }

    private companion object {
        const val HEADER_DEVICE_ID = "X-Device-Id"
        const val HEADER_CLIENT_TYPE = "X-Client-Type"
        const val CLIENT_TYPE_MOBILE = "mobile"
    }
}
