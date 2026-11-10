package top.fallingangel.dreamer.node.impact

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.BBoxModel
import top.fallingangel.dreamer.line.BBoxPort
import top.fallingangel.dreamer.node.core.ComfyNode
import top.fallingangel.dreamer.node.core.NodeDescriptor

class BBoxDetectorNode(id: Int) : ComfyNode(id) {
    lateinit var bbox: BBoxModel

    val bboxPort = output(BBoxPort(this, 0))

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf("model_name" to JsonPrimitive(bbox.value)),
            "UltralyticsDetectorProvider",
            "BBoxDetectorProvider",
        )
    }
}

inline fun Workflow.bboxDetector(block: BBoxDetectorNode.() -> Unit): BBoxDetectorNode {
    val bboxDetector = BBoxDetectorNode(nextId).apply(block)
    register(bboxDetector)
    return bboxDetector
}

fun Workflow.bboxDetector(bbox: BBoxModel): BBoxDetectorNode {
    return bboxDetector { this.bbox = bbox }
}