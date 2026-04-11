package top.fallingangel.dreamer.api

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.ExperimentalSerializationApi

@OptIn(ExperimentalSerializationApi::class)
val http = HttpClient(CIO) {
    install(Logging) {
        level = LogLevel.NONE
    }

    install(ContentNegotiation) {
        json(json)
    }
}