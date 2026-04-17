package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.line.ClipPort
import top.fallingangel.dreamer.line.PortManager
import kotlin.properties.Delegates

class CLIPLastLayerNode(id: Int) : ComfyNode(id) {
    lateinit var clip: ClipPort

    var stopAtClipLayer by Delegates.notNull<Int>()

    val clipPort = output(ClipPort(this, 0))

    override fun attach(manager: PortManager) {
        manager.bind(::clip)
    }

    override fun describe(): NodeDescriptor {
        require(stopAtClipLayer < 0) { "stopAtClipLayer must be negative, got <$stopAtClipLayer>" }

        return NodeDescriptor(
            mapOf(
                "stop_at_clip_layer" to JsonPrimitive(stopAtClipLayer),
                "clip" to clip.toConnection(),
            ),
            "CLIPSetLastLayer",
            "CLIP Set Last Layer",
        )
    }
}

inline fun Workflow.clipLastLayer(block: CLIPLastLayerNode.() -> Unit): CLIPLastLayerNode {
    val layer = CLIPLastLayerNode(nextId).apply(block)
    register(layer)
    return layer
}

fun Workflow.clipLastLayer(stopAtClipLayer: Int): CLIPLastLayerNode {
    return clipLastLayer { this.stopAtClipLayer = stopAtClipLayer }
}