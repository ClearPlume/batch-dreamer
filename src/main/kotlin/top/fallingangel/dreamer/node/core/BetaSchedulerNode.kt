package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.line.ModelPort
import top.fallingangel.dreamer.line.PortManager
import top.fallingangel.dreamer.line.SigmasPort
import kotlin.properties.Delegates

class BetaSchedulerNode(id: Int) : ComfyNode(id) {
    lateinit var model: ModelPort

    var steps by Delegates.notNull<Int>()

    var alpha by Delegates.notNull<Double>()

    var beta by Delegates.notNull<Double>()

    val sigmasPort = output(SigmasPort(this, 0))

    override fun attach(manager: PortManager) {
        manager.bind(::model)
    }

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
                "model" to model.toConnection(),
                "steps" to JsonPrimitive(steps),
                "alpha" to JsonPrimitive(alpha),
                "beta" to JsonPrimitive(beta),
            ),
            "BetaSamplingScheduler",
            "BetaSamplingScheduler",
        )
    }
}

inline fun Workflow.betaScheduler(block: BetaSchedulerNode.() -> Unit): BetaSchedulerNode {
    val betaScheduler = BetaSchedulerNode(nextId).apply(block)
    register(betaScheduler)
    return betaScheduler
}