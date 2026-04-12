package top.fallingangel.dreamer.node.impact

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.BBoxDetector
import top.fallingangel.dreamer.line.BBoxPort
import top.fallingangel.dreamer.line.ProducesBBox
import top.fallingangel.dreamer.node.core.ComfyNode
import top.fallingangel.dreamer.node.core.NodeDescriptor

class BBoxDetectorNode(id: Int) : ComfyNode(id), ProducesBBox {
    override val bboxPort = BBoxPort(this, 0)

    lateinit var bbox: BBoxDetector

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf("model_name" to JsonPrimitive(bbox.value)),
            "UltralyticsDetectorProvider",
            "BBoxDetectorProvider",
        )
    }
}

fun Workflow.bboxDetector(bbox: BBoxDetector): BBoxDetectorNode {
    val bboxDetector = BBoxDetectorNode(nextId)
    bboxDetector.bbox = bbox
    register(bboxDetector)
    return bboxDetector
}