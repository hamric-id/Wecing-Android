package com.hamric.wecing.sharedLogic.utility

import kotlin.concurrent.Volatile

interface Logger {
    fun d(tag: String, message: String)
    fun e(tag: String, message: String, throwable: Throwable? = null)
}

object NoOpLogger : Logger {
    override fun d(tag: String, message: String) = Unit
    override fun e(tag: String, message: String, throwable: Throwable? ) = Unit
}

expect fun createPlatformLogger(enabled: Boolean): Logger

object AppLog {
    @Volatile
    private var delegate: Logger = NoOpLogger

    fun init(logger: Logger) {
        delegate = logger
    }

    fun d(tag: String, message: String) = delegate.d(tag, message)
    fun e(tag: String, message: String, throwable: Throwable? = null) =
        delegate.e(tag, message, throwable)
}

