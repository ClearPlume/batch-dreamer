package top.fallingangel.dreamer.node.impact

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.SegmModel
import top.fallingangel.dreamer.line.SegmPort
import top.fallingangel.dreamer.node.core.ComfyNode
import top.fallingangel.dreamer.node.core.NodeDescriptor

class SegmDetectorNode(id: Int) : ComfyNode(id) {
    lateinit var segm: SegmModel

    val segmPort = output(SegmPort(this, 1))

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf("model_name" to JsonPrimitive(segm.value)),
            "UltralyticsDetectorProvider",
            "SegmDetectorProvider",
        )
    }
}

inline fun Workflow.segmDetector(block: SegmDetectorNode.() -> Unit): SegmDetectorNode {
    val segmDetector = SegmDetectorNode(nextId).apply(block)
    register(segmDetector)
    return segmDetector
}

fun Workflow.segmDetector(segm: SegmModel): SegmDetectorNode {
    return segmDetector { this.segm = segm }
}