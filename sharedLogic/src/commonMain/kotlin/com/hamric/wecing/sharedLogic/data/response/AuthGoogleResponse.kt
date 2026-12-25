package com.hamric.wecing.sharedLogic.data.response

import com.hamric.wecing.sharedLogic.domain.model.AuthUser
import kotlinx.serialization.Serializable

@Serializable
data class AuthGoogleResponse(
    val accessToken: String,
    val refreshToken: String? = null,
    val expiresIn: Int? = null,
    val user: AuthUser
)

