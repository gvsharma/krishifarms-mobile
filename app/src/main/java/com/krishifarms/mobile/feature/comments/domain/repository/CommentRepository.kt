package com.krishifarms.mobile.feature.comments.domain.repository

import com.krishifarms.mobile.core.common.Result
import com.krishifarms.mobile.feature.comments.domain.model.Comment

interface CommentRepository {
    suspend fun listComments(entityType: String, entityId: String): Result<List<Comment>>
    suspend fun createComment(entityType: String, entityId: String, body: String): Result<Comment>
}
