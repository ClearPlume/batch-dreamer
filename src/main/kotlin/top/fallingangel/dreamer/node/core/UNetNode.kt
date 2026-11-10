package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.QuantMode
import top.fallingangel.dreamer.config.UNetModel
import top.fallingangel.dreamer.line.ModelPort

class UNetNode(id: Int) : ComfyNode(id) {
    lateinit var unet: UNetModel

    var weightDType = QuantMode.default

    val modelPort = output(ModelPort(this, 0))

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
                "unet_name" to JsonPrimitive(unet.value),
                "weight_dtype" to JsonPrimitive(weightDType)
            ),
            "UNETLoader",
            "Load Diffusion Model",
        )
    }
}

inline fun Workflow.unet(block: UNetNode.() -> Unit): UNetNode {
    val unet = UNetNode(nextId).apply(block)
    register(unet)
    return unet
}

fun Workflow.unet(model: UNetModel): UNetNode {
    return unet {
        unet = model
        weightDType = QuantMode.default
    }
}