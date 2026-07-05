package com.krishifarms.mobile.feature.comments.data

import com.krishifarms.mobile.core.network.ApiResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface CommentApi {
    @GET("comments")
    suspend fun listComments(
        @Query("entity_type") entityType: String,
        @Query("entity_id") entityId: String,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 50,
    ): ApiResponse<CommentListResponseDto>

    @POST("comments")
    suspend fun createComment(
        @Body request: CommentCreateRequestDto,
    ): ApiResponse<CommentDto>
}

@Serializable
data class CommentCreateRequestDto(
    @SerialName("entity_type") val entityType: String,
    @SerialName("entity_id") val entityId: String,
    val body: String,
    @SerialName("body_te") val bodyTe: String? = null,
)

@Serializable
data class CommentDto(
    val id: String,
    @SerialName("entity_type") val entityType: String,
    @SerialName("entity_id") val entityId: String,
    val body: String,
    @SerialName("body_te") val bodyTe: String? = null,
    @SerialName("author_user_id") val authorUserId: String,
    @SerialName("author_name") val authorName: String? = null,
    @SerialName("device_id") val deviceId: String? = null,
    @SerialName("client_type") val clientType: String? = null,
    @SerialName("created_at") val createdAt: String,
)

@Serializable
data class CommentListResponseDto(
    val items: List<CommentDto>,
    val total: Int,
    val page: Int,
    @SerialName("page_size") val pageSize: Int,
)
