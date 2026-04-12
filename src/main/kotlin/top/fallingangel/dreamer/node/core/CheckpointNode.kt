package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.Checkpoint
import top.fallingangel.dreamer.line.*

class CheckpointNode(id: Int) : ComfyNode(id), ProducesModel, ProducesClip, ProducesVAE {
    override val modelPort = ModelPort(this, 0)

    override val clipPort = ClipPort(this, 1)

    override val vaePort = VAEPort(this, 2)

    lateinit var ckpt: Checkpoint

    override fun produce(manager: PortManager) {
        manager.add(modelPort)
        manager.add(clipPort)
        manager.add(vaePort)
    }

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf("ckpt_name" to JsonPrimitive(ckpt.value)),
            "CheckpointLoaderSimple",
            "Load Checkpoint",
        )
    }
}

inline fun Workflow.checkpoint(block: CheckpointNode.() -> Unit): CheckpointNode {
    val node = CheckpointNode(nextId).apply(block)
    register(node)
    return node
}

fun Workflow.checkpoint(ckpt: Checkpoint): CheckpointNode {
    return checkpoint { this.ckpt = ckpt }
}