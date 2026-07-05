package com.krishifarms.mobile.feature.comments.di

import com.krishifarms.mobile.feature.comments.data.CommentApi
import com.krishifarms.mobile.feature.comments.data.repository.CommentRepositoryImpl
import com.krishifarms.mobile.feature.comments.domain.repository.CommentRepository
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
abstract class CommentModule {

    @Binds
    @Singleton
    abstract fun bindCommentRepository(impl: CommentRepositoryImpl): CommentRepository

    companion object {
        @Provides
        @Singleton
        fun provideCommentApi(
            @Named("authenticated_retrofit") retrofit: Retrofit,
        ): CommentApi = retrofit.create(CommentApi::class.java)
    }
}
