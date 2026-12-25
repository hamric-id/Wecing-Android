package com.hamric.wecing.sharedLogic.data.response

import com.hamric.wecing.sharedLogic.domain.model.AuthUser
import kotlinx.serialization.Serializable

@Serializable
data class AuthMeResponse(
    val user: AuthUser
)
