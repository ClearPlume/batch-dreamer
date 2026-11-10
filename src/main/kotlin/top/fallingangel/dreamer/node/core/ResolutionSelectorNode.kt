package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.AspectRatio
import top.fallingangel.dreamer.line.IntPort

class ResolutionSelectorNode(id: Int) : ComfyNode(id) {
    lateinit var aspectRatio: AspectRatio

    var megapixels = 1.0

    var multiple = 8

    val widthPort = output(IntPort(this, 0))

    val heightPort = output(IntPort(this, 1))

    override fun describe(): NodeDescriptor {
        require(megapixels in 0.1..16.0) { "megapixels must be between 0.1 and 16.0, got <$megapixels>" }
        require(multiple in 8..128) { "multiple must be between 8 and 128, got <$multiple>" }

        return NodeDescriptor(
            mapOf(
                "aspect_ratio" to JsonPrimitive(aspectRatio.value),
                "megapixels" to JsonPrimitive(megapixels),
                "multiple" to JsonPrimitive(multiple),
            ),
            "ResolutionSelector",
            "Resolution Selector",
        )
    }
}

inline fun Workflow.resolutionSelector(block: ResolutionSelectorNode.() -> Unit): ResolutionSelectorNode {
    val resolutionSelector = ResolutionSelectorNode(nextId).apply(block)
    register(resolutionSelector)
    return resolutionSelector
}
