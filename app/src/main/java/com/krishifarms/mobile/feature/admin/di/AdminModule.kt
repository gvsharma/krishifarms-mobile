package com.krishifarms.mobile.feature.admin.di

import com.krishifarms.mobile.feature.admin.data.remote.AdminApi
import com.krishifarms.mobile.feature.admin.data.repository.AdminRepositoryImpl
import com.krishifarms.mobile.feature.admin.domain.repository.AdminRepository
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
abstract class AdminRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAdminRepository(impl: AdminRepositoryImpl): AdminRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AdminApiModule {
    @Provides
    @Singleton
    fun provideAdminApi(
        @Named("authenticated_retrofit") retrofit: Retrofit,
    ): AdminApi = retrofit.create(AdminApi::class.java)
}
