package com.krishifarms.mobile.feature.legal.data.remote

import com.krishifarms.mobile.core.network.ApiResponse
import com.krishifarms.mobile.feature.legal.data.dto.AccountDeletionInfoDto
import com.krishifarms.mobile.feature.legal.data.dto.LegalLinksDto
import com.krishifarms.mobile.feature.legal.data.dto.PrivacyPolicyDto
import retrofit2.http.GET

interface LegalApi {

    @GET("legal/privacy")
    suspend fun getPrivacy(): ApiResponse<PrivacyPolicyDto>

    @GET("legal/account-deletion")
    suspend fun getAccountDeletion(): ApiResponse<AccountDeletionInfoDto>

    @GET("legal")
    suspend fun getLegalLinks(): ApiResponse<LegalLinksDto>
}
