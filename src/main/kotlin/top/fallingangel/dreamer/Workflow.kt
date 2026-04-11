package top.fallingangel.dreamer

import kotlinx.serialization.json.JsonObject
import top.fallingangel.dreamer.line.PortManager
import top.fallingangel.dreamer.node.core.ComfyNode

class Workflow {
    private val nodes = mutableListOf<ComfyNode>()
    private val manager = PortManager()

    val nextId: Int
        get() = nodes.size + 1

    fun register(node: ComfyNode) {
        nodes.add(node)
        node.attach(manager)
        node.produce(manager)
    }

    fun build(): JsonObject {
        val map = nodes.associate { it.id.toString() to it.toComfyApi() }
        return JsonObject(map)
    }
}

fun workflow(block: Workflow.() -> Unit): JsonObject {
    return Workflow().apply(block).build()
}