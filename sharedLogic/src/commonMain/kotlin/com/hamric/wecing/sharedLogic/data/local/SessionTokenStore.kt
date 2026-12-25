package com.hamric.wecing.sharedLogic.data.local

interface SessionTokenStore {
    suspend fun saveAccessToken(token: String)
    suspend fun getAccessToken(): String?
    suspend fun clear()
}
