package top.fallingangel.dreamer.node.core

import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.Upscaler
import top.fallingangel.dreamer.line.UpscalerPort

class UpscalerNode(id: Int) : ComfyNode(id) {
    val upscalerPort = UpscalerPort(this, 0)

    lateinit var upscaler: Upscaler

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf("model_name" to JsonPrimitive(upscaler)),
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

fun Workflow.upscaler(upscaler: Upscaler): UpscalerNode {
    return upscaler { this.upscaler = upscaler }
}