package com.hamric.wecing.feature.auth

import com.hamric.wecing.sharedLogic.domain.repository.AuthRepository

class BackendAuthGatewayImpl(
    private val repository: AuthRepository
) : BackendAuthGateway {

    override suspend fun restoreSession(): Result<AuthUserUi?> =
        repository.restoreSession().map { user ->
            user?.let { AuthUserUi(it.displayName, it.email, it.avatarUrl) }
        }

    override suspend fun exchangeGoogleIdToken(idToken: String): Result<AuthUserUi> =
        repository.signInWithGoogle(idToken).map { user ->
            AuthUserUi(user.displayName, user.email, user.avatarUrl)
        }

    override suspend fun signOut(): Result<Unit> = repository.signOut()
}
