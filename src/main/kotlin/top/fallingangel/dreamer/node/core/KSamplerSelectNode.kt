package top.fallingangel.dreamer.node.core

import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.Sampler
import top.fallingangel.dreamer.line.SamplerPort

class KSamplerSelectNode(id: Int) : ComfyNode(id) {
    lateinit var sampler: Sampler

    val samplerPort = output(SamplerPort(this, 0))

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf("sampler_name" to JsonPrimitive(sampler)),
            "KSamplerSelect",
            "KSamplerSelect",
        )
    }
}

inline fun Workflow.ksamplerSelect(block: KSamplerSelectNode.() -> Unit): KSamplerSelectNode {
    val ksamplerSelect = KSamplerSelectNode(nextId).apply(block)
    register(ksamplerSelect)
    return ksamplerSelect
}

fun Workflow.ksamplerSelect(sampler: Sampler): KSamplerSelectNode {
    return ksamplerSelect { this.sampler = sampler }
}