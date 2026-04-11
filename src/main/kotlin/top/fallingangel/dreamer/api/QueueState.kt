package top.fallingangel.dreamer.api

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class QueueState(
    private val queueRunning: List<List<JsonElement>>,
    private val queuePending: List<List<JsonElement>>,
) {
    val running = queueRunning.firstOrNull()?.get(1)?.jsonPrimitive?.content

    val remaining = queuePending.size
}