package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.ClipModel
import top.fallingangel.dreamer.config.Device
import top.fallingangel.dreamer.config.ClipMode
import top.fallingangel.dreamer.line.ClipPort

class ClipNode(id: Int) : ComfyNode(id) {
    lateinit var clip: ClipModel

    var type = ClipMode.stable_diffusion

    var device = Device.default

    val clipPort = output(ClipPort(this, 0))

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
                "clip_name" to JsonPrimitive(clip.value),
                "type" to JsonPrimitive(type),
                "device" to JsonPrimitive(device),
            ),
            "CLIPLoader",
            "Load Clip",
        )
    }
}

inline fun Workflow.clip(block: ClipNode.() -> Unit): ClipNode {
    val clipNode = ClipNode(nextId).apply(block)
    register(clipNode)
    return clipNode
}

fun Workflow.clip(clip: ClipModel): ClipNode {
    return clip {
        this.clip = clip
        type = ClipMode.stable_diffusion
        device = Device.default
    }
}