package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.LoRAModel
import top.fallingangel.dreamer.line.ClipPort
import top.fallingangel.dreamer.line.ModelPort
import top.fallingangel.dreamer.line.PortManager

class LoRANode(id: Int) : ComfyNode(id) {
    lateinit var model: ModelPort

    lateinit var clip: ClipPort

    lateinit var lora: LoRAModel

    var strengthModel = 1.0

    var strengthClip = 1.0

    val modelPort = output(ModelPort(this, 0))

    val clipPort = output(ClipPort(this, 1))

    override fun attach(manager: PortManager) {
        manager.bind(::model)
        manager.bind(::clip)
    }

    override fun describe(): NodeDescriptor {
        require(strengthModel in 0.0..1.0) { "strengthModel must be between 0.0 and 1.0, got <$strengthModel>" }
        require(strengthClip in 0.0..1.0) { "strengthClip must be between 0.0 and 1.0, got <$strengthClip>" }

        return NodeDescriptor(
            mapOf(
                "lora_name" to JsonPrimitive(lora.value),
                "strength_model" to JsonPrimitive(strengthModel),
                "strength_clip" to JsonPrimitive(strengthClip),
                "model" to model.toConnection(),
                "clip" to clip.toConnection(),
            ),
            "LoraLoader",
            "Load LoRA",
        )
    }
}

inline fun Workflow.lora(block: LoRANode.() -> Unit): LoRANode {
    val lora = LoRANode(nextId).apply(block)
    register(lora)
    return lora
}

fun Workflow.lora(lora: LoRAModel): LoRANode {
    return lora { this.lora = lora }
}