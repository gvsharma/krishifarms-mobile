package com.krishifarms.mobile.feature.users.data.remote

import com.krishifarms.mobile.core.network.ApiResponse
import com.krishifarms.mobile.feature.users.data.dto.SessionListResponse
import com.krishifarms.mobile.feature.users.data.dto.UserSelfUpdateRequest
import com.krishifarms.mobile.feature.users.data.dto.UserSelfUpdateResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

interface UsersApi {

    @PATCH("users/me")
    suspend fun updateMe(
        @Body request: UserSelfUpdateRequest,
    ): ApiResponse<UserSelfUpdateResponse>

    @DELETE("users/me")
    suspend fun deleteMyAccount(): ApiResponse<Map<String, String>>

    @GET("users/me/sessions")
    suspend fun listMySessions(): ApiResponse<SessionListResponse>

    @DELETE("users/me/sessions/{session_id}")
    suspend fun revokeSession(
        @Path("session_id") sessionId: String,
    ): ApiResponse<Map<String, String>>
}
