package com.krishifarms.mobile.feature.legal.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PrivacyPolicyDto(
    val title: String = "KrishiFarms Privacy Policy",
    val url: String,
    @SerialName("support_email") val supportEmail: String = "",
    val summary: String = "",
)

@Serializable
data class AccountDeletionInfoDto(
    val title: String = "Delete account & data",
    val url: String,
    @SerialName("support_email") val supportEmail: String = "",
    @SerialName("supports_in_app_deletion") val supportsInAppDeletion: Boolean = true,
    @SerialName("in_app_path") val inAppPath: String = "DELETE /users/me",
    val instructions: String = "",
)

@Serializable
data class LegalLinksDto(
    val privacy: PrivacyPolicyDto,
    @SerialName("account_deletion") val accountDeletion: AccountDeletionInfoDto,
)
