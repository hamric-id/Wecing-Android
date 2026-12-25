package com.hamric.wecing.sharedLogic.data.repository

import com.hamric.wecing.sharedLogic.data.local.SessionTokenStore
import com.hamric.wecing.sharedLogic.data.remote.AuthApiClient
import com.hamric.wecing.sharedLogic.data.response.AuthGoogleResponse
import com.hamric.wecing.sharedLogic.domain.model.AuthUser
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuthRepositoryImplTest {

    private class FakeSessionTokenStore(
        initialToken: String? = null
    ) : SessionTokenStore {
        var currentToken: String? = initialToken
        var saveCount = 0
        var clearCount = 0

        override suspend fun saveAccessToken(token: String) {
            currentToken = token
            saveCount++
        }

        override suspend fun getAccessToken(): String? = currentToken

        override suspend fun clear() {
            currentToken = null
            clearCount++
        }
    }

    private fun createApiClient(
        meStatus: HttpStatusCode = HttpStatusCode.OK,
        meBody: String = """
            {
              "user": {
                "id": 1,
                "email": "mhamzahr@gmail.com",
                "name": "Muhammad Hamzah Robbani",
                "avatarUrl": "https://lh3.googleusercontent.com/a/avatar.png"
              }
            }
        """.trimIndent(),
        googleStatus: HttpStatusCode = HttpStatusCode.OK,
        googleBody: String = """
            {
              "accessToken": "fresh-access-token",
              "refreshToken": "fresh-refresh-token",
              "expiresIn": 900,
              "user": {
                "id": 1,
                "email": "mhamzahr@gmail.com",
                "name": "Muhammad Hamzah Robbani",
                "avatarUrl": "https://lh3.googleusercontent.com/a/avatar.png"
              }
            }
        """.trimIndent(),
        onRequest: (path: String) -> Unit = {}
    ): AuthApiClient {
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            onRequest(path)
            when {
                path.endsWith("/auth/me") -> respond(
                    content = meBody,
                    status = meStatus,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                path.endsWith("/auth/google") -> respond(
                    content = googleBody,
                    status = googleStatus,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                else -> respond(content = "{}", status = HttpStatusCode.NotFound)
            }
        }

        val httpClient = HttpClient(engine) {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        isLenient = false
                    }
                )
            }
        }
        return AuthApiClient(httpClient = httpClient, baseUrl = "https://hamric.co/api")
    }

    @Test
    fun restoreSession_returnsNullWithoutCallingApi_whenNoTokenStored() = runTest {
        var calledPaths = mutableListOf<String>()
        val store = FakeSessionTokenStore(initialToken = null)
        val repo = AuthRepositoryImpl(
            apiClient = createApiClient(onRequest = { calledPaths.add(it) }),
            tokenStore = store
        )

        val result = repo.restoreSession()

        assertTrue(result.isSuccess)
        assertNull(result.getOrNull())
        assertTrue(calledPaths.isEmpty())
    }

    @Test
    fun restoreSession_callsFetchMe_whenTokenExists() = runTest {
        var calledPaths = mutableListOf<String>()
        val store = FakeSessionTokenStore(initialToken = "stored-token")
        val repo = AuthRepositoryImpl(
            apiClient = createApiClient(onRequest = { calledPaths.add(it) }),
            tokenStore = store
        )

        val result = repo.restoreSession()

        assertTrue(result.isSuccess)
        assertEquals(listOf("/api/auth/me"), calledPaths)
        assertEquals(
            AuthUser(
                id = 1,
                displayName = "Muhammad Hamzah Robbani",
                email = "mhamzahr@gmail.com",
                avatarUrl = "https://lh3.googleusercontent.com/a/avatar.png"
            ),
            result.getOrNull()
        )
    }

    @Test
    fun signInWithGoogle_savesAccessToken_andReturnsUser() = runTest {
        val store = FakeSessionTokenStore()
        val repo = AuthRepositoryImpl(
            apiClient = createApiClient(),
            tokenStore = store
        )

        val result: Result<AuthUser> = repo.signInWithGoogle("google-id-token")

        assertTrue(result.isSuccess)
        assertEquals("fresh-access-token", store.currentToken)
        assertEquals(1, store.saveCount)
        assertEquals("Muhammad Hamzah Robbani", result.getOrNull()?.displayName)
        assertEquals("https://lh3.googleusercontent.com/a/avatar.png", result.getOrNull()?.avatarUrl)
    }

    @Test
    fun signInWithGoogle_returnsFailure_whenBackendRejectsToken() = runTest {
        val store = FakeSessionTokenStore()
        val repo = AuthRepositoryImpl(
            apiClient = createApiClient(
                googleStatus = HttpStatusCode.Unauthorized,
                googleBody = """{"error":"Invalid Google ID token"}"""
            ),
            tokenStore = store
        )

        val result = repo.signInWithGoogle("bad-token")

        assertTrue(result.isFailure)
        assertNull(store.currentToken)
        assertEquals(0, store.saveCount)
    }

    @Test
    fun signOut_clearsStoredToken() = runTest {
        val store = FakeSessionTokenStore(initialToken = "active-token")
        val repo = AuthRepositoryImpl(
            apiClient = createApiClient(),
            tokenStore = store
        )

        val result = repo.signOut()

        assertTrue(result.isSuccess)
        assertNull(store.currentToken)
        assertEquals(1, store.clearCount)
    }
}
