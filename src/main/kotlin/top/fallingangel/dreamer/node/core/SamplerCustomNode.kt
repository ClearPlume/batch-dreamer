package top.fallingangel.dreamer.node.core

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.line.*
import kotlin.properties.Delegates

class SamplerCustomNode(id: Int) : ComfyNode(id) {
    lateinit var model: ModelPort

    lateinit var positive: ConditioningPort

    lateinit var negative: ConditioningPort

    lateinit var sampler: SamplerPort

    lateinit var sigmas: SigmasPort

    lateinit var latent: LatentPort

    var addNoise = true

    var seed by Delegates.notNull<ULong>()

    var cfg by Delegates.notNull<Double>()

    val latentPort = LatentPort(this, 0)

    val denoisedLatentPort = output(LatentPort(this, 1))

    override fun attach(manager: PortManager) {
        with(manager) {
            bind(::model)
            bind(::sampler)
            bind(::sigmas)
            bind(::latent)
        }
    }

    @OptIn(ExperimentalSerializationApi::class)
    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
                "model" to model.toConnection(),
                "positive" to positive.toConnection(),
                "negative" to negative.toConnection(),
                "sampler" to sampler.toConnection(),
                "sigmas" to sigmas.toConnection(),
                "latent_image" to latent.toConnection(),
                "add_noise" to JsonPrimitive(addNoise),
                "noise_seed" to JsonPrimitive(seed),
                "cfg" to JsonPrimitive(cfg),
            ),
            "SamplerCustom",
            "SamplerCustom",
        )
    }
}

inline fun Workflow.samplerCustom(block: SamplerCustomNode.() -> Unit): SamplerCustomNode {
    val samplerCustom = SamplerCustomNode(nextId).apply(block)
    register(samplerCustom)
    return samplerCustom
}