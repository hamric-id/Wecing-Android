package com.hamric.wecing.sharedLogic.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class AuthApiClientTest {

    private fun createClient(
        handler: suspend io.ktor.client.engine.mock.MockRequestHandleScope.(
            io.ktor.client.request.HttpRequestData
        ) -> io.ktor.client.request.HttpResponseData
    ): AuthApiClient {
        val engine = MockEngine { request -> handler(request) }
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
        return AuthApiClient(
            httpClient = httpClient,
            baseUrl = "https://hamric.co/api"
        )
    }

    @Test
    fun loginWithGoogle_sendsPostWithIdToken_andParsesUserIncludingAvatarUrl() = runTest {
        val client = createClient { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("https://hamric.co/api/auth/google", request.url.toString())
            assertEquals("application/json", request.body.contentType?.toString())

            respond(
                content = """
                    {
                      "accessToken": "access-123",
                      "refreshToken": "refresh-456",
                      "expiresIn": 900,
                      "user": {
                        "id": 1,
                        "email": "mhamzahr@gmail.com",
                        "name": "Muhammad Hamzah Robbani",
                        "avatarUrl": "https://lh3.googleusercontent.com/a/avatar.png"
                      }
                    }
                """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }

        val response = client.loginWithGoogle("google-id-token")

        assertEquals("access-123", response.accessToken)
        assertEquals(1, response.user.id)
        assertEquals("mhamzahr@gmail.com", response.user.email)
        assertEquals("Muhammad Hamzah Robbani", response.user.displayName)
        assertEquals("https://lh3.googleusercontent.com/a/avatar.png", response.user.avatarUrl)
    }

    @Test
    fun fetchMe_sendsGetWithBearerToken_andUnwrapsUserWhenAvatarUrlIsNull() = runTest {
        val client = createClient { request ->
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("https://hamric.co/api/auth/me", request.url.toString())
            assertEquals("Bearer access-123", request.headers[HttpHeaders.Authorization])

            respond(
                content = """
                    {
                      "user": {
                        "id": 1,
                        "email": "mhamzahr@gmail.com",
                        "name": "Muhammad Hamzah Robbani",
                        "avatarUrl": null
                      }
                    }
                """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }

        val user = client.fetchMe("access-123")

        assertEquals(1, user.id)
        assertEquals("mhamzahr@gmail.com", user.email)
        assertEquals("Muhammad Hamzah Robbani", user.displayName)
        assertNull(user.avatarUrl)
    }

    @Test
    fun fetchMe_throwsOn401Unauthorized() = runTest {
        val client = createClient {
            respond(
                content = """{"error":"Invalid or expired token"}""",
                status = HttpStatusCode.Unauthorized,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }

        assertFailsWith<Exception> {
            client.fetchMe("expired-token")
        }
    }

    @Test
    fun loginWithGoogle_throwsOnMalformedJson() = runTest {
        val client = createClient {
            respond(
                content = """{"accessToken":"ok","user":{"id":"not-an-int"}}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }

        assertFailsWith<Exception> {
            client.loginWithGoogle("google-id-token")
        }
    }
}
