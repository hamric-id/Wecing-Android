
package com.hamric.wecing.sharedLogic.utility

import android.util.Log
import io.ktor.client.plugins.logging.Logger

actual fun KtorLogger(): Logger = object : Logger {
    override fun log(message: String) {
        Log.d("WecingHttp", message)
    }
}
