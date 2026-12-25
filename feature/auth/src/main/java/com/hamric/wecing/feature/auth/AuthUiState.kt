package com.hamric.wecing.feature.auth

data class AuthUserUi(
    val displayName: String?,
    val email: String,
    val avatarUrl: String?
)

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Authenticated(val user: AuthUserUi) : AuthUiState
    data class Failed(val message: String) : AuthUiState
}
