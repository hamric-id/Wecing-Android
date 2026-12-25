package com.hamric.wecing.sharedLogic.data.remote

import com.hamric.wecing.sharedLogic.data.request.GoogleLoginRequest
import com.hamric.wecing.sharedLogic.data.response.AuthGoogleResponse
import com.hamric.wecing.sharedLogic.data.response.AuthMeResponse
import com.hamric.wecing.sharedLogic.domain.model.AuthUser
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.serialization.Serializable


class AuthApiClient(
    private val httpClient: HttpClient,
    private val baseUrl: String
) {
    suspend fun loginWithGoogle(idToken: String): AuthGoogleResponse {
        return httpClient.post("$baseUrl/auth/google") {
            contentType(ContentType.Application.Json)
            setBody(GoogleLoginRequest(idToken = idToken))
        }.body()
    }

    suspend fun fetchMe(accessToken: String): AuthUser {
        return httpClient.get("$baseUrl/auth/me") {
            header(HttpHeaders.Authorization, "Bearer $accessToken")
        }.body<AuthMeResponse>().user
    }
}
