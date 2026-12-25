package com.hamric.wecing.feature.auth

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.hamric.wecing.sharedLogic.utility.AppLog

interface GoogleIdTokenProvider {
    suspend fun requestGoogleIdToken(activity: Activity): Result<String>
}

class CredentialManagerGoogleProvider(
    private val serverClientId: String
) : GoogleIdTokenProvider {
    override suspend fun requestGoogleIdToken(activity: Activity): Result<String> = runCatching {
        require(serverClientId.isNotBlank()) { "GID_CLIENT_ID_WEB is blank" }

        val credentialManager = CredentialManager.create(activity)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(serverClientId)
            .setAutoSelectEnabled(false)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        val result = credentialManager.getCredential(request = request, context = activity)
        GoogleIdTokenCredential.createFrom(result.credential.data).idToken
    }.onFailure { e ->
        if (e is GetCredentialException) {
            AppLog.e("WecingAuth", "GetCredentialException type=${e.type} msg=${e.errorMessage}", e)
        } else {
            AppLog.e("WecingAuth", "Google sign-in error: ${e.javaClass.simpleName}: ${e.message}", e)
        }
    }
}
