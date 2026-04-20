package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.Checkpoint
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class BetaSchedulerNodeTest {
    @Test
    fun `produce correct json`() {
        val workflow = workflow {
            checkpoint(Checkpoint.miaomiaoAnimeReality_ckn10)

            betaScheduler {
                steps = 60
                alpha = 0.7
                beta = 0.85
            }
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "ckpt_name": "miaomiaoAnimeReality_ckn10.safetensors"
                    },
                    "class_type": "CheckpointLoaderSimple",
                    "_meta": {
                        "title": "Load Checkpoint"
                    }
                },
                "2": {
                    "inputs": {
                        "model": [
                            "1",
                            0
                        ],
                        "steps": 60,
                        "alpha": 0.7,
                        "beta": 0.85
                    },
                    "class_type": "BetaSamplingScheduler",
                    "_meta": {
                        "title": "BetaSamplingScheduler"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}