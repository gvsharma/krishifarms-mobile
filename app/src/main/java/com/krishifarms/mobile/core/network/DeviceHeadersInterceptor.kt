package com.krishifarms.mobile.core.network

import com.krishifarms.mobile.core.locale.LocalePreferences
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceHeadersInterceptor @Inject constructor(
    private val deviceIdStore: DeviceIdStore,
    private val localePreferences: LocalePreferences,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val locale = LocalePreferences.normalize(localePreferences.currentLocaleTag())
        val request = chain.request().newBuilder()
            .header(HEADER_DEVICE_ID, deviceIdStore.getDeviceId())
            .header(HEADER_CLIENT_TYPE, CLIENT_TYPE_MOBILE)
            .header(HEADER_ACCEPT_LANGUAGE, locale)
            .build()
        return chain.proceed(request)
    }

    private companion object {
        const val HEADER_DEVICE_ID = "X-Device-Id"
        const val HEADER_CLIENT_TYPE = "X-Client-Type"
        const val HEADER_ACCEPT_LANGUAGE = "Accept-Language"
        const val CLIENT_TYPE_MOBILE = "mobile"
    }
}
