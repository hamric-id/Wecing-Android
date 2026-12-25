package com.hamric.wecing.sharedLogic.data.request

import kotlinx.serialization.Serializable

@Serializable
data class GoogleLoginRequest(val idToken: String)

