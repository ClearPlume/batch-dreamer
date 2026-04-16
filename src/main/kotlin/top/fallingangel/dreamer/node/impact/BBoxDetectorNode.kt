package top.fallingangel.dreamer.node.impact

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.BBox
import top.fallingangel.dreamer.line.BBoxPort
import top.fallingangel.dreamer.line.PortManager
import top.fallingangel.dreamer.line.ProducesBBox
import top.fallingangel.dreamer.node.core.ComfyNode
import top.fallingangel.dreamer.node.core.NodeDescriptor

class BBoxDetectorNode(id: Int) : ComfyNode(id), ProducesBBox {
    override val bboxPort = BBoxPort(this, 0)

    lateinit var bbox: BBox

    override fun produce(manager: PortManager) {
        manager.add(bboxPort)
    }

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

fun Workflow.bboxDetector(bbox: BBox): BBoxDetectorNode {
    return bboxDetector { this.bbox = bbox }
}