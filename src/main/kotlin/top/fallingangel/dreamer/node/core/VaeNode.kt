package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.VaeModel
import top.fallingangel.dreamer.line.VAEPort

class VaeNode(id: Int) : ComfyNode(id) {
    lateinit var vae: VaeModel

    val vaePort = output(VAEPort(this, 0))

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf("vae_name" to JsonPrimitive(vae.value)),
            "VAELoader",
            "Load VAE Model",
        )
    }
}

inline fun Workflow.vae(block: VaeNode.() -> Unit): VaeNode {
    val vaeNode = VaeNode(nextId).apply(block)
    register(vaeNode)
    return vaeNode
}

fun Workflow.vae(vae: VaeModel): VaeNode {
    return vae { this.vae = vae }
}