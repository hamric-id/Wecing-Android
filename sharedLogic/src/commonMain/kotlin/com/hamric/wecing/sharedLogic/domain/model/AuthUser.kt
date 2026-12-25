package com.hamric.wecing.sharedLogic.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthUser(
    val id: Int,
    @SerialName("name")
    val displayName: String? = null,
    val email: String,
    @SerialName("avatarUrl")
    val avatarUrl: String? = null
)
