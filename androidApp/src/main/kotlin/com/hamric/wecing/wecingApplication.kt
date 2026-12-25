package com.hamric.wecing

import android.app.Application
import com.hamric.wecing.core.security.EncryptedTokenStore
import com.hamric.wecing.feature.auth.authFeatureModule
import com.hamric.wecing.sharedLogic.data.local.SessionTokenStore
import com.hamric.wecing.sharedLogic.di.sharedLogicModule
import com.hamric.wecing.sharedLogic.utility.AppLog
import com.hamric.wecing.sharedLogic.utility.createPlatformLogger
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module

class wecingApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        AppLog.init(createPlatformLogger(enabled = BuildConfig.DEBUG))

        startKoin {
            androidContext(this@wecingApplication)
            modules(
                module {
                    single<SessionTokenStore> { EncryptedTokenStore(androidContext()) }
                },
                sharedLogicModule(
                    baseUrl = "https://"+BuildConfig.API_BASE_URL,
                    enableNetworkLogs = BuildConfig.DEBUG
                ),
                authFeatureModule()
            )
        }
    }
}
