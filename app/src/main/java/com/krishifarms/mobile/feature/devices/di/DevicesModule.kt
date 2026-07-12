package com.krishifarms.mobile.feature.devices.di

import com.krishifarms.mobile.feature.devices.data.remote.DevicesApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DevicesModule {

    @Provides
    @Singleton
    fun provideDevicesApi(
        @Named("authenticated_retrofit") retrofit: Retrofit,
    ): DevicesApi = retrofit.create(DevicesApi::class.java)
}
