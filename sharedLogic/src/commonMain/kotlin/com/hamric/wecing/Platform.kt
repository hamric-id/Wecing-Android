package com.hamric.wecing

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
