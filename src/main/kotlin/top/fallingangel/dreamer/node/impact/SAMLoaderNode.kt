package top.fallingangel.dreamer.node.impact

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.DeviceMode
import top.fallingangel.dreamer.config.Sam
import top.fallingangel.dreamer.line.PortManager
import top.fallingangel.dreamer.line.ProducesSam
import top.fallingangel.dreamer.line.SamPort
import top.fallingangel.dreamer.node.core.ComfyNode
import top.fallingangel.dreamer.node.core.NodeDescriptor

class SAMLoaderNode(id: Int) : ComfyNode(id), ProducesSam {
    override val samPort = SamPort(this, 0)

    lateinit var sam: Sam

    var deviceMode = DeviceMode.AUTO

    override fun produce(manager: PortManager) {
        manager.add(samPort)
    }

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

inline fun Workflow.samLoader(block: SAMLoaderNode.() -> Unit): SAMLoaderNode {
    val samNode = SAMLoaderNode(nextId).apply(block)
    register(samNode)
    return samNode
}

fun Workflow.samLoader(sam: Sam, deviceMode: DeviceMode = DeviceMode.AUTO): SAMLoaderNode {
    return samLoader {
        this.sam = sam
        this.deviceMode = deviceMode
    }
}