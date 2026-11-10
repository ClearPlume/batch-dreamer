package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.line.ModelPort
import top.fallingangel.dreamer.line.PortManager

class SkipLayerGuidanceNode(id: Int) : ComfyNode(id) {
    lateinit var model: ModelPort

    var doubleLayers = emptyList<Int>()

    var singleLayers = emptyList<Int>()

    var startPercent = 0.0

    var endPercent = 1.0

    val modelPort = output(ModelPort(this, 0))

    override fun attach(manager: PortManager) {
        manager.bind(::model)
    }

    override fun describe(): NodeDescriptor {
        require(doubleLayers.all { it >= 0 }) { "doubleLayers must be non-negative, got <$doubleLayers>" }
        require(singleLayers.all { it >= 0 }) { "singleLayers must be non-negative, got <$singleLayers>" }
        require(startPercent in 0.0..1.0) { "startPercent must be between 0 and 1.0, got <$startPercent>" }
        require(endPercent in 0.0..1.0) { "endPercent must be between 0 and 1.0, got <$endPercent>" }
        require(startPercent <= endPercent) { "startPercent must not exceed endPercent, got <$startPercent> and <$endPercent>" }

        return NodeDescriptor(
            mapOf(
                "double_layers" to JsonPrimitive(doubleLayers.joinToString(", ")),
                "single_layers" to JsonPrimitive(singleLayers.joinToString(", ")),
                "start_percent" to JsonPrimitive(startPercent),
                "end_percent" to JsonPrimitive(endPercent),
                "model" to model.toConnection(),
            ),
            "SkipLayerGuidanceDiTSimple",
            "SkipLayerGuidanceDiTSimple",
        )
    }
}

inline fun Workflow.skipLayerGuidance(block: SkipLayerGuidanceNode.() -> Unit): SkipLayerGuidanceNode {
    val skipLayerGuidance = SkipLayerGuidanceNode(nextId).apply(block)
    register(skipLayerGuidance)
    return skipLayerGuidance
}
