package top.fallingangel.dreamer

import kotlinx.coroutines.delay
import top.fallingangel.dreamer.api.clearQueue
import top.fallingangel.dreamer.api.http
import top.fallingangel.dreamer.api.interruptCurrent
import top.fallingangel.dreamer.api.queueState
import top.fallingangel.dreamer.config.Checkpoint
import top.fallingangel.dreamer.config.Sampler
import top.fallingangel.dreamer.config.Scheduler
import top.fallingangel.dreamer.workflow.Shot
import top.fallingangel.dreamer.workflow.prelude.prod
import top.fallingangel.dreamer.workflow.prelude.test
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

    val sfw = arrayOf<Shot>(
    )

    val nsfw = arrayOf<Shot>(
    )

    val shots = sfw.slice(listOf(0, 1).filter { false }) + nsfw.slice(listOf(0, 1, 2).filter { false })

    for (shot in shots) {
        repeat(10) {
            prod(
                "芭芭拉",
                shot,
                Checkpoint.miaomiaoHarem_v195,
                1024,
                1536,
                Random.nextULong(),
                30,
                5.0,
                Sampler.euler_ancestral,
                Scheduler.karras,
                2,
            )
        }
    }
}