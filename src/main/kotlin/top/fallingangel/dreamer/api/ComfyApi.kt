package top.fallingangel.dreamer.api

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.serialization.json.JsonObject
import top.fallingangel.dreamer.workflow.WorkflowJson

suspend fun HttpClient.queueState(): QueueState {
    return get("http://localhost:8188/queue").body()
}

suspend fun HttpClient.sendPrompt(workflow: WorkflowJson) {
    post("http://127.0.0.1:8188/prompt") {
        contentType(ContentType.Application.Json)
        setBody(mapOf("prompt" to workflow))
    }
}

suspend fun HttpClient.sendPrompt(workflow: JsonObject) {
    post("http://127.0.0.1:8188/prompt") {
        contentType(ContentType.Application.Json)
        setBody(mapOf("prompt" to workflow))
    }
}

suspend fun HttpClient.interruptCurrent() {
    post("http://127.0.0.1:8188/interrupt")
}

suspend fun HttpClient.clearQueue() {
    post("http://127.0.0.1:8188/queue") {
        contentType(ContentType.Application.Json)
        setBody(mapOf("clear" to true))
    }
}

suspend fun HttpClient.free() {
    post("http://127.0.0.1:8188/free") {
        contentType(ContentType.Application.Json)
        setBody(
            mapOf(
                "unload_models" to true,
                "free_memory" to true,
            )
        )
    }
}