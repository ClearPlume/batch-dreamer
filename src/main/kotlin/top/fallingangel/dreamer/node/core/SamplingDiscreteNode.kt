package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.Sampling
import top.fallingangel.dreamer.line.ModelPort
import top.fallingangel.dreamer.line.PortManager
import kotlin.properties.Delegates

class SamplingDiscreteNode(id: Int) : ComfyNode(id) {
    lateinit var model: ModelPort

    lateinit var sampling: Sampling

    var zsnr by Delegates.notNull<Boolean>()

    val modelPort = output(ModelPort(this, 0))

    override fun attach(manager: PortManager) {
        manager.bind(::model)
    }

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
                "sampling" to JsonPrimitive(sampling),
                "zsnr" to JsonPrimitive(zsnr),
                "model" to model.toConnection(),
            ),
            "ModelSamplingDiscrete",
            "ModelSamplingDiscrete",
        )
    }
}

inline fun Workflow.discrete(block: SamplingDiscreteNode.() -> Unit): SamplingDiscreteNode {
    val discrete = SamplingDiscreteNode(nextId).apply(block)
    register(discrete)
    return discrete
}