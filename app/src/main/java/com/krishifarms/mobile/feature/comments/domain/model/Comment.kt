package com.krishifarms.mobile.feature.comments.domain.model

data class Comment(
    val id: String,
    val entityType: String,
    val entityId: String,
    val body: String,
    val authorName: String,
    val createdAt: String,
)
