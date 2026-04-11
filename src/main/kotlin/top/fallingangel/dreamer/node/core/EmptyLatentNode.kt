package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.line.LatentPort
import top.fallingangel.dreamer.line.PortManager
import top.fallingangel.dreamer.line.ProducesLatent
import kotlin.properties.Delegates

class EmptyLatentNode(id: Int) : ComfyNode(id), ProducesLatent {
    override val latentPort = LatentPort(this, 0)

    var width by Delegates.notNull<Int>()

    var height by Delegates.notNull<Int>()

    var batchSize = 1

    override fun produce(manager: PortManager) {
        manager.add(latentPort)
    }

    override fun describe(): NodeDescriptor {
        require(width > 0) { "width must be a positive number, got <$width>" }
        require(width % 8 == 0) { "width must be divisible by 8, got <$width>" }
        require(height > 0) { "height must be a positive number, got <$height>" }
        require(height % 8 == 0) { "height must be divisible by 8, got <$height>" }
        require(batchSize > 0) { "batchSize must be a positive number, got <$batchSize>" }

        return NodeDescriptor(
            mapOf(
                "width" to JsonPrimitive(width),
                "height" to JsonPrimitive(height),
                "batch_size" to JsonPrimitive(batchSize),
            ),
            "EmptyLatentImage",
            "Empty Latent Image",
        )
    }
}

inline fun Workflow.emptyLatent(block: EmptyLatentNode.() -> Unit): EmptyLatentNode {
    val emptyLatent = EmptyLatentNode(nextId).apply(block)
    register(emptyLatent)
    return emptyLatent
}