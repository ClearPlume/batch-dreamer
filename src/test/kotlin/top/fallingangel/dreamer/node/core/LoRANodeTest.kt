package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestLoRA
import top.fallingangel.dreamer.TestCheckpoint
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class LoRANodeTest {
    @Test
    fun `produce correct json`() {
        val ckpt = TestCheckpoint()
        val lora = TestLoRA()

        val workflow = workflow {
            checkpoint(ckpt)
            lora(lora)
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
                        "lora_name": "${lora.value}",
                        "strength_model": 1.0,
                        "strength_clip": 1.0,
                        "model": [
                            "1",
                            0
                        ],
                        "clip": [
                            "1",
                            1
                        ]
                    },
                    "class_type": "LoraLoader",
                    "_meta": {
                        "title": "Load LoRA"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}