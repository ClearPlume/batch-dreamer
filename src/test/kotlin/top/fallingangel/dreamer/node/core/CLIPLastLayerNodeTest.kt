package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.Checkpoint
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class CLIPLastLayerNodeTest {
    @Test
    fun `produce correct json`() {
        val ckpt = Checkpoint.miaomiaoHarem_v20

        val workflow = workflow {
            checkpoint(ckpt)
            clipLastLayer(-2)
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
                        "stop_at_clip_layer": -2,
                        "clip": [
                            "1",
                            1
                        ]
                    },
                    "class_type": "CLIPSetLastLayer",
                    "_meta": {
                        "title": "CLIP Set Last Layer"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}