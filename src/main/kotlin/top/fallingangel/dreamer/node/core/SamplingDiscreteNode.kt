package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.Sampling
import top.fallingangel.dreamer.line.ModelPort
import top.fallingangel.dreamer.line.PortManager
import top.fallingangel.dreamer.line.ProducesModel
import kotlin.properties.Delegates

class SamplingDiscreteNode(id: Int) : ComfyNode(id), ProducesModel {
    override val modelPort = ModelPort(this, 0)

    lateinit var model: ModelPort

    lateinit var sampling: Sampling

    var zsnr by Delegates.notNull<Boolean>()

    override fun attach(manager: PortManager) {
        if (!::model.isInitialized) {
            model = manager.latest()
        }
    }

    override fun produce(manager: PortManager) {
        manager.add(modelPort)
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