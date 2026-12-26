package top.fallingangel.dreamer.node.impact

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.DeviceMode
import top.fallingangel.dreamer.config.SamModel
import top.fallingangel.dreamer.line.SamPort
import top.fallingangel.dreamer.node.core.ComfyNode
import top.fallingangel.dreamer.node.core.NodeDescriptor

class SAMNode(id: Int) : ComfyNode(id) {
    lateinit var sam: SamModel

    var deviceMode = DeviceMode.AUTO

    val samPort = output(SamPort(this, 0))

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
                "model_name" to JsonPrimitive(sam.value),
                "device_mode" to JsonPrimitive(deviceMode),
            ),
            "SAMLoader",
            "SAMLoader (Impact)",
        )
    }
}

inline fun Workflow.sam(block: SAMNode.() -> Unit): SAMNode {
    val samNode = SAMNode(nextId).apply(block)
    register(samNode)
    return samNode
}

fun Workflow.sam(sam: SamModel, deviceMode: DeviceMode = DeviceMode.AUTO): SAMNode {
    return sam {
        this.sam = sam
        this.deviceMode = deviceMode
    }
}
