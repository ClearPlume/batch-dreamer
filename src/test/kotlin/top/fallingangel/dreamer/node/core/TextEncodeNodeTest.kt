package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.Checkpoint
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class TextEncodeNodeTest {
    @Test
    fun `produce correct json`() {
        val ckpt = Checkpoint.miaomiaoHarem_v20

        val workflow = workflow {
            checkpoint(ckpt)
            textEncode("Ayaka")
            textEncode("bad face")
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
                        "text": "Ayaka",
                        "clip": [
                            "1",
                            1
                        ]
                    },
                    "class_type": "CLIPTextEncode",
                    "_meta": {
                        "title": "CLIP Text Encode (Prompt)"
                    }
                },
                "3": {
                    "inputs": {
                        "text": "bad face",
                        "clip": [
                            "1",
                            1
                        ]
                    },
                    "class_type": "CLIPTextEncode",
                    "_meta": {
                        "title": "CLIP Text Encode (Prompt)"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}