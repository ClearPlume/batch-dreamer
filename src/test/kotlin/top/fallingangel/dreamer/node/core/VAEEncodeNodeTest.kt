package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestCheckpoint
import top.fallingangel.dreamer.line.int
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class VAEEncodeNodeTest {
    @Test
    fun `produce correct json`() {
        val ckpt = TestCheckpoint()

        val workflow = workflow {
            checkpoint(ckpt)

            val latent = emptyLatent {
                width = int(1024)
                height = int(1536)
            }

            vaeDecode(latent.latentPort)

            vaeEncode()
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
                        "width": 1024,
                        "height": 1536,
                        "batch_size": 1
                    },
                    "class_type": "EmptyLatentImage",
                    "_meta": {
                        "title": "Empty Latent Image"
                    }
                },
                "3": {
                    "inputs": {
                        "samples": [
                            "2",
                            0
                        ],
                        "vae": [
                            "1",
                            2
                        ]
                    },
                    "class_type": "VAEDecode",
                    "_meta": {
                        "title": "VAE Decode"
                    }
                },
                "4": {
                    "inputs": {
                        "pixels": [
                            "3",
                            0
                        ],
                        "vae": [
                            "1",
                            2
                        ]
                    },
                    "class_type": "VAEEncode",
                    "_meta": {
                        "title": "VAE Encode"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}