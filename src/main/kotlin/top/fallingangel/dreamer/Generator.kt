package top.fallingangel.dreamer

import kotlinx.coroutines.delay
import top.fallingangel.dreamer.api.clearQueue
import top.fallingangel.dreamer.api.http
import top.fallingangel.dreamer.api.interruptCurrent
import top.fallingangel.dreamer.api.queueState
import top.fallingangel.dreamer.config.*
import top.fallingangel.dreamer.node.core.basicScheduler
import top.fallingangel.dreamer.node.core.clip
import top.fallingangel.dreamer.node.core.unet
import top.fallingangel.dreamer.node.core.vae
import top.fallingangel.dreamer.workflow.prelude.anima
import kotlin.random.Random
import kotlin.random.nextULong
import kotlin.time.Duration.Companion.milliseconds

suspend fun main(args: Array<String>) {
    if (args.isNotEmpty()) {
        suspend fun queueState() {
            val state = http.queueState()

            if (state.running == null) {
                println("Currently, there are no prompts running.")
                return
            }

            println("Remaining prompt number: ${state.remaining}, current running prompt id: ${state.running}")
        }
        when (val arg = args[0]) {
            "clear" -> {
                queueState()
                http.clearQueue()
                delay(1000.milliseconds)
                http.interruptCurrent()
                delay(1000.milliseconds)
                queueState()
            }

            "state" -> queueState()

            else -> throw IllegalArgumentException("Unknown argument: $arg")
        }
        return
    }

    val sfw = listOf(
        Shot(
            "S1｜",
            """
            """.trimIndent(),
            """
            """.trimIndent(),
            """
            """.trimIndent(),
        ),
        Shot(
            "S2｜",
            """
            """.trimIndent(),
            """
            """.trimIndent(),
            """
            """.trimIndent(),
        ),
    )

    val nsfw = listOf(
        Shot(
            "N1｜",
            """
            """.trimIndent(),
            """
            """.trimIndent(),
            """
            """.trimIndent(),
        ),
        Shot(
            "N2｜",
            """
            """.trimIndent(),
            """
            """.trimIndent(),
            """
            """.trimIndent(),
        ),
        Shot(
            "Sg｜",
            """
            """.trimIndent(),
            """
            """.trimIndent(),
            """
            """.trimIndent(),
        ),
    )

    val shots = sfw.filterByIndex { true } + nsfw.filterByIndex { true }

    @Suppress("ConstantConditionIf")
    if (true) {
        for ((_, positive, _, negative) in shots) {
            repeat(10) {
                anima(
                    "",
                    {
                        unet(UNet.reanimate_v20)
                        clip(Clip.qwen_3_06b_base)
                        vae(Vae.qwen_image_vae)
                    },
                    positive,
                    negative,
                    40,
                    5.0,
                    {
                        basicScheduler {
                            scheduler = Scheduler.sgm_uniform
                            steps = it
                            denoise = 1.0
                        }
                    },
                    Sampler.res_multistep,
                    1024,
                    1536,
                    Random.nextULong(),
                    // upscaler = null,
                    dateDelta = -1,
                )
            }
        }
    } else {
        if (true) {
            shots.forEach(::println)
        } else {
            shots
                .map { it.positive.prompt() }
                .forEach(::println)
        }
    }
}

private inline fun <T> Iterable<T>.filterByIndex(predicate: (index: Int) -> Boolean): Iterable<T> {
    return filterIndexed { index, _ -> predicate(index) }
}

private data class Shot(
    val name: String,
    val positive: String,
    val faceImprove: String,
    val negative: String,
) {
    override fun toString(): String {
        return """$name

```
$positive

---

${faceImprove.ifBlank { "<no face improve>" }}

---

$negative
```
"""
    }
}
