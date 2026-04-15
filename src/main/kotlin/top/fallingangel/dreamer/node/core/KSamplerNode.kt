package top.fallingangel.dreamer.node.core

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.Sampler
import top.fallingangel.dreamer.config.Scheduler
import top.fallingangel.dreamer.line.*
import kotlin.properties.Delegates

class KSamplerNode(id: Int) : ComfyNode(id), ProducesLatent {
    override val latentPort = LatentPort(this, 0)

    lateinit var model: ModelPort

    lateinit var positive: ConditioningPort

    lateinit var negative: ConditioningPort

    lateinit var latentImage: LatentPort

    var seed by Delegates.notNull<ULong>()

    var steps by Delegates.notNull<Int>()

    var cfg by Delegates.notNull<Double>()

    lateinit var sampler: Sampler

    lateinit var scheduler: Scheduler

    var denoise by Delegates.notNull<Double>()

    override fun attach(manager: PortManager) {
        if (!::model.isInitialized) {
            model = manager.latest()
        }
        if (!::latentImage.isInitialized) {
            latentImage = manager.latest()
        }
    }

    override fun produce(manager: PortManager) {
        manager.add(latentPort)
    }

    @OptIn(ExperimentalSerializationApi::class)
    override fun describe(): NodeDescriptor {
        require(steps in 1..10000) { "steps must between 1 and 10000, got: <$steps>" }
        require(cfg in 0.0..100.0) { "cfg must be between 0 and 100.0, got: <$cfg>" }
        require(denoise in 0.0..1.0) { "denoise must be between 0 and 1.0, got: <$denoise>" }

        return NodeDescriptor(
            mapOf(
                "seed" to JsonPrimitive(seed),
                "steps" to JsonPrimitive(steps),
                "cfg" to JsonPrimitive(cfg),
                "sampler_name" to JsonPrimitive(sampler),
                "scheduler" to JsonPrimitive(scheduler.value),
                "denoise" to JsonPrimitive(denoise),
                "model" to model.toConnection(),
                "positive" to positive.toConnection(),
                "negative" to negative.toConnection(),
                "latent_image" to latentImage.toConnection(),
            ),
            "KSampler",
            "KSampler",
        )
    }
}

inline fun Workflow.sampler(block: KSamplerNode.() -> Unit): KSamplerNode {
    val sampler = KSamplerNode(nextId).apply(block)
    register(sampler)
    return sampler
}