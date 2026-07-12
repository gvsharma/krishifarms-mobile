package com.krishifarms.mobile.feature.users.di

import com.krishifarms.mobile.feature.users.data.remote.UsersApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UsersModule {

    @Provides
    @Singleton
    fun provideUsersApi(
        @Named("authenticated_retrofit") retrofit: Retrofit,
    ): UsersApi = retrofit.create(UsersApi::class.java)
}
