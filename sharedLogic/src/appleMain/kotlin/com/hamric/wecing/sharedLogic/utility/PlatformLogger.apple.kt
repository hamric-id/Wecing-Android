package com.hamric.wecing.sharedLogic.utility

import platform.Foundation.NSLog

actual fun createPlatformLogger(enabled: Boolean): Logger =
    if (enabled) AppleLogger() else NoOpLogger

private class AppleLogger : Logger {
    override fun d(tag: String, message: String) {
        NSLog("[$tag] D: %s", message)
    }

    override fun e(tag: String, message: String, throwable: Throwable?) {
        if (throwable != null) {
            NSLog("[$tag] E: %s | %s", message, throwable.message ?: throwable.toString())
        } else {
            NSLog("[$tag] E: %s", message)
        }
    }
}
