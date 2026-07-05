package com.krishifarms.mobile.feature.comments.data.repository

import com.krishifarms.mobile.core.common.Result
import com.krishifarms.mobile.core.network.NetworkResult
import com.krishifarms.mobile.core.network.safeApiCall
import com.krishifarms.mobile.feature.comments.data.CommentApi
import com.krishifarms.mobile.feature.comments.data.CommentCreateRequestDto
import com.krishifarms.mobile.feature.comments.data.CommentDto
import com.krishifarms.mobile.feature.comments.domain.model.Comment
import com.krishifarms.mobile.feature.comments.domain.repository.CommentRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommentRepositoryImpl @Inject constructor(
    private val commentApi: CommentApi,
) : CommentRepository {

    override suspend fun listComments(entityType: String, entityId: String): Result<List<Comment>> {
        return when (
            val result = safeApiCall {
                commentApi.listComments(entityType = entityType, entityId = entityId)
            }
        ) {
            is NetworkResult.Success -> Result.Success(result.data.data.items.map { it.toDomain() })
            is NetworkResult.Error -> Result.Error(result.message)
        }
    }

    override suspend fun createComment(
        entityType: String,
        entityId: String,
        body: String,
    ): Result<Comment> {
        return when (
            val result = safeApiCall {
                commentApi.createComment(
                    CommentCreateRequestDto(
                        entityType = entityType,
                        entityId = entityId,
                        body = body.trim(),
                    ),
                )
            }
        ) {
            is NetworkResult.Success -> Result.Success(result.data.data.toDomain())
            is NetworkResult.Error -> Result.Error(result.message)
        }
    }

    private fun CommentDto.toDomain(): Comment = Comment(
        id = id,
        entityType = entityType,
        entityId = entityId,
        body = body,
        authorName = authorName.orEmpty().ifBlank { "Unknown" },
        createdAt = createdAt,
    )
}
