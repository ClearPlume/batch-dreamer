package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.UpscalerModel
import top.fallingangel.dreamer.line.UpscalerPort

class UpscalerNode(id: Int) : ComfyNode(id) {
    lateinit var upscaler: UpscalerModel

    val upscalerPort = UpscalerPort(this, 0)

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf("model_name" to JsonPrimitive(upscaler.value)),
            "UpscaleModelLoader",
            "Load Upscale Model",
        )
    }
}

inline fun Workflow.upscaler(block: UpscalerNode.() -> Unit): UpscalerNode {
    val upscalerNode = UpscalerNode(nextId).apply(block)
    register(upscalerNode)
    return upscalerNode
}

fun Workflow.upscaler(upscaler: UpscalerModel): UpscalerNode {
    return upscaler { this.upscaler = upscaler }
}