package com.hamric.wecing.sharedLogic.utility

import io.ktor.client.plugins.logging.Logger
import platform.Foundation.NSLog

actual fun KtorLogger(): Logger = object : Logger {
    override fun log(message: String) {
        NSLog("WecingHttp: %s", message)
    }
}
