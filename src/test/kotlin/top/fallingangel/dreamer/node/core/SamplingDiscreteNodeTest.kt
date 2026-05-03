package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.Checkpoint
import top.fallingangel.dreamer.config.Sampling
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class SamplingDiscreteNodeTest {
    @Test
    fun `produce correct json`() {
        val ckpt = Checkpoint.miaomiaoHarem_v20

        val workflow = workflow {
            checkpoint(ckpt)
            discrete {
                sampling = Sampling.eps
                zsnr = false
            }
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "ckpt_name": "${ckpt.value}"
                    },
                    "class_type": "CheckpointLoaderSimple",
                    "_meta": {
                        "title": "Load Checkpoint"
                    }
                },
                "2": {
                    "inputs": {
                        "sampling": "eps",
                        "zsnr": false,
                        "model": [
                            "1",
                            0
                        ]
                    },
                    "class_type": "ModelSamplingDiscrete",
                    "_meta": {
                        "title": "ModelSamplingDiscrete"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}