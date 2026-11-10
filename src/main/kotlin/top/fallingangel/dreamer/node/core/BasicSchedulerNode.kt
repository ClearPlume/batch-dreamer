package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.Scheduler
import top.fallingangel.dreamer.line.ModelPort
import top.fallingangel.dreamer.line.PortManager
import top.fallingangel.dreamer.line.SigmasPort
import kotlin.properties.Delegates

class BasicSchedulerNode(id: Int) : ComfyNode(id) {
    lateinit var model: ModelPort

    var scheduler by Delegates.notNull<Scheduler>()

    var steps by Delegates.notNull<Int>()

    var denoise by Delegates.notNull<Double>()

    val sigmasPort = output(SigmasPort(this, 0))

    override fun attach(manager: PortManager) {
        manager.bind(::model)
    }

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
                "model" to model.toConnection(),
                "scheduler" to JsonPrimitive(scheduler),
                "steps" to JsonPrimitive(steps),
                "denoise" to JsonPrimitive(denoise),
            ),
            "BasicScheduler",
            "BasicScheduler",
        )
    }
}

inline fun Workflow.basicScheduler(block: BasicSchedulerNode.() -> Unit): BasicSchedulerNode {
    val basicScheduler = BasicSchedulerNode(nextId).apply(block)
    register(basicScheduler)
    return basicScheduler
}