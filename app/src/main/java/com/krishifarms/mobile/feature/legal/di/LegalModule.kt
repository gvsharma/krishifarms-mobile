package com.krishifarms.mobile.feature.legal.di

import com.krishifarms.mobile.feature.legal.data.remote.LegalApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LegalModule {

    @Provides
    @Singleton
    fun provideLegalApi(
        @Named("authenticated_retrofit") retrofit: Retrofit,
    ): LegalApi = retrofit.create(LegalApi::class.java)
}
