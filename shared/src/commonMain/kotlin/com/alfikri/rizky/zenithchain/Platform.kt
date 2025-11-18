package com.alfikri.rizky.zenithchain

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform