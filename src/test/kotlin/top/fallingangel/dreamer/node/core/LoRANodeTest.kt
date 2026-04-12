package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.Checkpoint
import top.fallingangel.dreamer.config.LoRA
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class LoRANodeTest {
    @Test
    fun `produce correct json`() {
        val workflow = workflow {
            checkpoint(Checkpoint.miaomiaoHarem_v195)
            lora(LoRA.`Yidhari_-_Zenless_Zone_Zero_ZZZ_-_Illustrious`)
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "ckpt_name": "miaomiaoHarem_v195.safetensors"
                    },
                    "class_type": "CheckpointLoaderSimple",
                    "_meta": {
                        "title": "Load Checkpoint"
                    }
                },
                "2": {
                    "inputs": {
                        "lora_name": "Yidhari_-_Zenless_Zone_Zero_ZZZ_-_Illustrious.safetensors",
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