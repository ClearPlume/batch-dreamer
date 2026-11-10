package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.line.IntInput
import top.fallingangel.dreamer.line.IntLiteral
import top.fallingangel.dreamer.line.LatentPort

class EmptyLatentNode(id: Int) : ComfyNode(id) {
    lateinit var width: IntInput

    lateinit var height: IntInput

    var batchSize = 1

    val latentPort = output(LatentPort(this, 0))

    override fun describe(): NodeDescriptor {
        (width as? IntLiteral)?.value?.let {
            require(it > 0) { "width must be a positive number, got <$it>" }
            require(it % 8 == 0) { "width must be divisible by 8, got <$it>" }
        }
        (height as? IntLiteral)?.value?.let {
            require(it > 0) { "height must be a positive number, got <$it>" }
            require(it % 8 == 0) { "height must be divisible by 8, got <$it>" }
        }
        require(batchSize > 0) { "batchSize must be a positive number, got <$batchSize>" }

        return NodeDescriptor(
            mapOf(
                "width" to width.toJson(),
                "height" to height.toJson(),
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

fun Workflow.emptyLatent(resolution: ResolutionSelectorNode): EmptyLatentNode {
    return emptyLatent {
        width = resolution.widthPort
        height = resolution.heightPort
    }
}
