package com.hamric.wecing.feature.auth

interface BackendAuthGateway {
    suspend fun restoreSession(): Result<AuthUserUi?>
    suspend fun exchangeGoogleIdToken(idToken: String): Result<AuthUserUi>
    suspend fun signOut(): Result<Unit>
}