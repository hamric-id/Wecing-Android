package com.hamric.wecing.sharedLogic.data.repository

import com.hamric.wecing.sharedLogic.data.local.SessionTokenStore
import com.hamric.wecing.sharedLogic.data.remote.AuthApiClient
import com.hamric.wecing.sharedLogic.domain.model.AuthUser
import com.hamric.wecing.sharedLogic.domain.repository.AuthRepository


class AuthRepositoryImpl(
    private val apiClient: AuthApiClient,
    private val tokenStore: SessionTokenStore
) : AuthRepository {

    override suspend fun restoreSession(): Result<AuthUser?> = runCatching {
        val token = tokenStore.getAccessToken() ?: return@runCatching null
        apiClient.fetchMe(token)
    }

    override suspend fun signInWithGoogle(idToken: String): Result<AuthUser> = runCatching {
        val response = apiClient.loginWithGoogle(idToken)
        tokenStore.saveAccessToken(response.accessToken)
        response.user
    }

    override suspend fun signOut(): Result<Unit> = runCatching {
        tokenStore.clear()
    }
}
