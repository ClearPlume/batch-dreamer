package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.CheckpointModel
import top.fallingangel.dreamer.line.ClipPort
import top.fallingangel.dreamer.line.ModelPort
import top.fallingangel.dreamer.line.VAEPort

class CheckpointNode(id: Int) : ComfyNode(id) {
    lateinit var ckpt: CheckpointModel

    val modelPort = output(ModelPort(this, 0))

    val clipPort = output(ClipPort(this, 1))

    val vaePort = output(VAEPort(this, 2))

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

fun Workflow.checkpoint(ckpt: CheckpointModel): CheckpointNode {
    return checkpoint { this.ckpt = ckpt }
}