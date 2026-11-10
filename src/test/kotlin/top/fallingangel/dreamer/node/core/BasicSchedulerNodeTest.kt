package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestUNet
import top.fallingangel.dreamer.config.Scheduler
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class BasicSchedulerNodeTest {
    @Test
    fun `produce correct json`() {
        val diffusion = TestUNet()

        val workflow = workflow {
            unet(diffusion)

            basicScheduler {
                scheduler = Scheduler.normal
                steps = 8
                denoise = 1.0
            }
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "unet_name": "${diffusion.value}",
                        "weight_dtype": "default"
                    },
                    "class_type": "UNETLoader",
                    "_meta": {
                        "title": "Load Diffusion Model"
                    }
                },
                "2": {
                    "inputs": {
                        "model": [
                            "1",
                            0
                        ],
                        "scheduler": "normal",
                        "steps": 8,
                        "denoise": 1.0
                    },
                    "class_type": "BasicScheduler",
                    "_meta": {
                        "title": "BasicScheduler"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}