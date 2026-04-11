package top.fallingangel.dreamer.api

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy

@OptIn(ExperimentalSerializationApi::class)
val json = Json {
    prettyPrint = true
    namingStrategy = JsonNamingStrategy.SnakeCase
}