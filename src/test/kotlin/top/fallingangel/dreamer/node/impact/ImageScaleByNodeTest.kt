package top.fallingangel.dreamer.node.impact

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestCheckpoint
import top.fallingangel.dreamer.line.int
import top.fallingangel.dreamer.config.UpscaleMethod
import top.fallingangel.dreamer.node.core.checkpoint
import top.fallingangel.dreamer.node.core.emptyLatent
import top.fallingangel.dreamer.node.core.imageScaleBy
import top.fallingangel.dreamer.node.core.vaeDecode
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class ImageScaleByNodeTest {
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

            imageScaleBy {
                method = UpscaleMethod.lanczos
                scale = 2.0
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
                        "image": [
                            "3",
                            0
                        ],
                        "upscale_method": "lanczos",
                        "scale_by": 2.0
                    },
                    "class_type": "ImageScaleBy",
                    "_meta": {
                        "title": "Upscale Image By"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}