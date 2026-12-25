package com.hamric.wecing.sharedLogic.di

import com.hamric.wecing.sharedLogic.data.remote.AuthApiClient
import com.hamric.wecing.sharedLogic.data.repository.AuthRepositoryImpl
import com.hamric.wecing.sharedLogic.domain.repository.AuthRepository
import com.hamric.wecing.sharedLogic.utility.KtorLogger
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel

import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module


fun sharedLogicModule(
    baseUrl: String,
    enableNetworkLogs: Boolean = false
) = module {
    single {
        HttpClient {
            install(HttpTimeout) {
                requestTimeoutMillis = 30_000
                connectTimeoutMillis = 15_000
                socketTimeoutMillis = 30_000
            }
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        isLenient = false
                    }
                )
            }
            if (enableNetworkLogs) {
                install(Logging) {
                    logger = KtorLogger()
                    level = LogLevel.ALL
                }
            }
        }
    }
    single { AuthApiClient(httpClient = get(), baseUrl = baseUrl) }
    single<AuthRepository> { AuthRepositoryImpl(apiClient = get(), tokenStore = get()) }
}
