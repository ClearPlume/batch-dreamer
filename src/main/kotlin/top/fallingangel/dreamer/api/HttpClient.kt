package top.fallingangel.dreamer.api

import io.ktor.client.*
import io.ktor.client.engine.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.ExperimentalSerializationApi

@OptIn(ExperimentalSerializationApi::class)
val http = HttpClient(CIO) {
    engine {
        proxy = ProxyBuilder.http("http://127.0.0.1:10808/")
        requestTimeout = 0
    }

    install(Logging) {
        level = LogLevel.NONE
    }

    install(ContentNegotiation) {
        json(json)
    }
}