package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.LoRA
import top.fallingangel.dreamer.line.*

class LoRANode(id: Int) : ComfyNode(id), ProducesModel, ProducesClip {
    override val modelPort = ModelPort(this, 0)

    override val clipPort = ClipPort(this, 1)

    lateinit var model: ModelPort

    lateinit var clip: ClipPort

    lateinit var lora: LoRA

    var strengthModel = 1.0

    var strengthClip = 1.0

    override fun attach(manager: PortManager) {
        if (!::model.isInitialized) {
            model = manager.latest()
        }

        if (!::clip.isInitialized) {
            clip = manager.latest()
        }
    }

    override fun produce(manager: PortManager) {
        manager.add(modelPort)
        manager.add(clipPort)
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

fun Workflow.lora(lora: LoRA): LoRANode {
    return lora { this.lora = lora }
}