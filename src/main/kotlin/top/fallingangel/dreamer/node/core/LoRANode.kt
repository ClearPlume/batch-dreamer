package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.LoRAModel
import top.fallingangel.dreamer.line.ClipPort
import top.fallingangel.dreamer.line.ModelPort
import top.fallingangel.dreamer.line.PortManager

class LoRANode(id: Int) : ComfyNode(id) {
    lateinit var model: ModelPort

    lateinit var lora: LoRAModel

    var strength = 1.0

    class ClipConfig {
        lateinit var clip: ClipPort
        var strength = 1.0
    }

    private var clipConfig: ClipConfig? = null

    fun clip(block: ClipConfig.() -> Unit) {
        clipConfig = ClipConfig().apply(block)
    }

    fun clip(strength: Double = 1.0) {
        clip { this.strength = strength }
    }

    val modelPort = output(ModelPort(this, 0))

    val clipPort = ClipPort(this, 1)
        get() {
            check(clipConfig != null) { "LoRA node $id has no CLIP output. Configure clip() first." }
            return field
        }

    override fun attach(manager: PortManager) {
        manager.bind(::model)
        clipConfig?.let { manager.bind(it::clip) }
    }

    override fun produce(manager: PortManager) {
        super.produce(manager)
        if (clipConfig != null) manager.add(clipPort)
    }

    override fun describe(): NodeDescriptor {
        require(strength in 0.0..1.0) { "strength must be between 0.0 and 1.0, got <$strength>" }
        val config = clipConfig
        val params = buildMap {
            put("lora_name", JsonPrimitive(lora.value))
            put("strength_model", JsonPrimitive(strength))
            put("model", model.toConnection())
            if (config != null) {
                require(config.strength in 0.0..1.0) { "clip.strength must be between 0.0 and 1.0, got <${config.strength}>" }
                put("strength_clip", JsonPrimitive(config.strength))
                put("clip", config.clip.toConnection())
            }
        }

        return NodeDescriptor(
            params,
            if (config == null) "LoraLoaderModelOnly" else "LoraLoader",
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
