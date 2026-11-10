package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.line.IntInput
import top.fallingangel.dreamer.line.IntLiteral
import top.fallingangel.dreamer.line.LatentPort

class EmptyFlux2LatentNode(id: Int) : ComfyNode(id) {
    lateinit var width: IntInput

    lateinit var height: IntInput

    var batchSize = 1

    val latentPort = output(LatentPort(this, 0))

    override fun describe(): NodeDescriptor {
        (width as? IntLiteral)?.value?.let {
            require(it >= 16) { "width must be at least 16, got <$it>" }
            require(it % 16 == 0) { "width must be divisible by 16, got <$it>" }
        }
        (height as? IntLiteral)?.value?.let {
            require(it >= 16) { "height must be at least 16, got <$it>" }
            require(it % 16 == 0) { "height must be divisible by 16, got <$it>" }
        }
        require(batchSize > 0) { "batchSize must be a positive number, got <$batchSize>" }

        return NodeDescriptor(
            mapOf(
                "width" to width.toJson(),
                "height" to height.toJson(),
                "batch_size" to JsonPrimitive(batchSize),
            ),
            "EmptyFlux2LatentImage",
            "Empty Flux 2 Latent",
        )
    }
}

inline fun Workflow.emptyFlux2Latent(block: EmptyFlux2LatentNode.() -> Unit): EmptyFlux2LatentNode {
    val emptyFlux2Latent = EmptyFlux2LatentNode(nextId).apply(block)
    register(emptyFlux2Latent)
    return emptyFlux2Latent
}

fun Workflow.emptyFlux2Latent(resolution: ResolutionSelectorNode): EmptyFlux2LatentNode {
    return emptyFlux2Latent {
        width = resolution.widthPort
        height = resolution.heightPort
    }
}
