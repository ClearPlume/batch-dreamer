package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.FlowSampling
import top.fallingangel.dreamer.line.ModelPort
import top.fallingangel.dreamer.line.PortManager
import kotlin.properties.Delegates

class ModelSamplingAuraFlowNode(id: Int) : ComfyNode(id) {
    lateinit var model: ModelPort

    var shift by Delegates.notNull<Double>()

    var sampling = FlowSampling.flow

    val modelPort = output(ModelPort(this, 0))

    override fun attach(manager: PortManager) {
        manager.bind(::model)
    }

    override fun describe(): NodeDescriptor {
        require(shift in 0.0..100.0) { "shift must be between 0 and 100.0, got <$shift>" }

        return NodeDescriptor(
            mapOf(
                "shift" to JsonPrimitive(shift),
                "sampling" to JsonPrimitive(sampling),
                "model" to model.toConnection(),
            ),
            "ModelSamplingAuraFlow",
            "ModelSamplingAuraFlow",
        )
    }
}

inline fun Workflow.auraFlow(block: ModelSamplingAuraFlowNode.() -> Unit): ModelSamplingAuraFlowNode {
    val auraFlow = ModelSamplingAuraFlowNode(nextId).apply(block)
    register(auraFlow)
    return auraFlow
}
