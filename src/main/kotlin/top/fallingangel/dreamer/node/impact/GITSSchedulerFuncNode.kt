@file:Suppress("SpellCheckingInspection")

package top.fallingangel.dreamer.node.impact

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.line.PortManager
import top.fallingangel.dreamer.line.ProducesSchedulerFunc
import top.fallingangel.dreamer.line.SchedulerFuncPort
import top.fallingangel.dreamer.node.core.ComfyNode
import top.fallingangel.dreamer.node.core.NodeDescriptor

class GITSSchedulerFuncNode(id: Int) : ComfyNode(id), ProducesSchedulerFunc {
    override val schedulerFuncPort = SchedulerFuncPort(this, 0)

    var coeff = 1.2

    var denoise = 1.0

    override fun produce(manager: PortManager) {
        manager.add(schedulerFuncPort)
    }
    
    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
                "coeff" to JsonPrimitive(coeff),
                "denoise" to JsonPrimitive(denoise),
            ),
            "GITSSchedulerFuncProvider",
            "GITSScheduler Func Provider",
        )
    }
}

fun Workflow.gitsSchedulerFunx(coeff: Double = 1.2, denoise: Double = 1.0): GITSSchedulerFuncNode {
    val gitsNode = GITSSchedulerFuncNode(nextId)

    gitsNode.coeff = coeff
    gitsNode.denoise = denoise

    register(gitsNode)
    return gitsNode
}