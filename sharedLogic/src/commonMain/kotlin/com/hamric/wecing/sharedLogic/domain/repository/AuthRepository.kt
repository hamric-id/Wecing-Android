package com.hamric.wecing.sharedLogic.domain.repository

import com.hamric.wecing.sharedLogic.domain.model.AuthUser

interface AuthRepository {
    suspend fun restoreSession(): Result<AuthUser?>
    suspend fun signInWithGoogle(idToken: String): Result<AuthUser>
    suspend fun signOut(): Result<Unit>
}
