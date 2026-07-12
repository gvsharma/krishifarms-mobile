package com.krishifarms.mobile.feature.fieldservices.di

import com.krishifarms.mobile.feature.fieldservices.data.remote.FieldServiceApi
import com.krishifarms.mobile.feature.fieldservices.data.repository.FieldServiceRepositoryImpl
import com.krishifarms.mobile.feature.fieldservices.domain.repository.FieldServiceRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FieldServiceRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindFieldServiceRepository(impl: FieldServiceRepositoryImpl): FieldServiceRepository
}

@Module
@InstallIn(SingletonComponent::class)
object FieldServiceApiModule {
    @Provides
    @Singleton
    fun provideFieldServiceApi(
        @Named("authenticated_retrofit") retrofit: Retrofit,
    ): FieldServiceApi = retrofit.create(FieldServiceApi::class.java)
}
