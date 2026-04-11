package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.line.ClipPort
import top.fallingangel.dreamer.line.PortManager
import top.fallingangel.dreamer.line.ProducesClip
import kotlin.properties.Delegates

class CLIPLastLayerNode(id: Int) : ComfyNode(id), ProducesClip {
    override val clipPort = ClipPort(this, 0)

    lateinit var clip: ClipPort

    var stopAtClipLayer by Delegates.notNull<Int>()

    override fun attach(manager: PortManager) {
        if (!::clip.isInitialized) {
            clip = manager.latest()
        }
    }

    override fun produce(manager: PortManager) {
        manager.add(clipPort)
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