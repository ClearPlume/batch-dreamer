package top.fallingangel.dreamer

import kotlinx.coroutines.delay
import top.fallingangel.dreamer.api.clearQueue
import top.fallingangel.dreamer.api.http
import top.fallingangel.dreamer.api.interruptCurrent
import top.fallingangel.dreamer.api.queueState
import top.fallingangel.dreamer.config.Checkpoint
import top.fallingangel.dreamer.workflow.Shot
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
            test(
                name = "芭芭拉",
                shot = shot,
                ckpt = Checkpoint.oneObsession_v21Anime,
                width = 1024,
                height = 1536,
                seed = Random.nextULong(),
                steps = 60,
                dateDelta = 3,
            )
        }
    }
}