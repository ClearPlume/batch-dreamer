package top.fallingangel.dreamer.node.core

import io.kotest.assertions.throwables.shouldThrowExactly
import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestLoRA
import top.fallingangel.dreamer.TestCheckpoint
import top.fallingangel.dreamer.TestUNet
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class LoRANodeTest {
    @Test
    fun `model only needs no clip and has no clip output`() {
        val style = TestLoRA()
        val graph = workflow {
            unet(TestUNet())
            val node = lora(style)
            shouldThrowExactly<IllegalStateException> { node.clipPort }
        }

        graph["2"] shouldBe json.parseToJsonElement(
            """
            {
                "inputs": {
                    "lora_name": "${style.value}",
                    "strength_model": 1.0,
                    "model": ["1", 0]
                },
                "class_type": "LoraLoaderModelOnly",
                "_meta": { "title": "Load LoRA" }
            }
            """.trimIndent()
        )
    }

    @Test
    fun `model only leaves the original clip as the sole candidate`() {
        val graph = workflow {
            checkpoint(TestCheckpoint())
            lora(TestLoRA())
            textEncode("prompt")
        }
        graph["3"]!!.jsonObject["inputs"]!!.jsonObject["clip"] shouldBe json.parseToJsonElement("""["1", 1]""")
    }

    @Test
    fun `clip shorthand keeps strengths independent and exposes slot one`() {
        val graph = workflow {
            checkpoint(TestCheckpoint())
            val style = lora {
                lora = TestLoRA()
                strength = 0.6
                clip(0.8)
            }
            textEncode {
                text = "prompt"
                clip = style.clipPort
            }
        }
        val inputs = graph["2"]!!.jsonObject["inputs"]!!.jsonObject
        inputs["strength_model"] shouldBe JsonPrimitive(0.6)
        inputs["strength_clip"] shouldBe JsonPrimitive(0.8)
        graph["3"]!!.jsonObject["inputs"]!!.jsonObject["clip"] shouldBe json.parseToJsonElement("""["2", 1]""")
    }

    @Test
    fun `zero strength still registers a second clip candidate`() {
        val error = shouldThrowExactly<IllegalStateException> {
            workflow {
                checkpoint(TestCheckpoint())
                lora {
                    lora = TestLoRA()
                    clip(0.0)
                }
                textEncode("prompt")
            }
        }
        error.message shouldBe "Ambiguous <class top.fallingangel.dreamer.line.ClipPort> port: 2 available, use explicit reference"
    }

    @Test
    fun `configured clip requires an input`() {
        shouldThrowExactly<IllegalStateException> {
            workflow {
                unet(TestUNet())
                lora {
                    lora = TestLoRA()
                    clip()
                }
            }
        }
    }

    @Test
    fun `default clip binds automatically and produces full loader json`() {
        val ckpt = TestCheckpoint()
        val lora = TestLoRA()

        val workflow = workflow {
            checkpoint(ckpt)
            lora {
                this.lora = lora
                clip()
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
