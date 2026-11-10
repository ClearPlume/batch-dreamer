package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestCheckpoint
import top.fallingangel.dreamer.line.int
import top.fallingangel.dreamer.config.Extension
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class ImageSaverNodeTest {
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

            imageSaver {
                name = "布偶熊"
                path = "C:\\Users\\15203\\ComfyUI\\output\\20260219"
                extension = Extension.png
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
                        "filename": "布偶熊",
                        "extension": "png",
                        "path": "C:\\Users\\15203\\ComfyUI\\output\\20260219",
                        "lossless_webp": true,
                        "quality_jpeg_or_webp": 100,
                        "optimize_png": false,
                        "embed_workflow": false,
                        "save_workflow_as_json": false,
                        "counter": 1,
                        "time_format": "%Y-%m-%d-%H%M%S",
                        "show_preview": false,
                        "images": [
                            "3",
                            0
                        ]
                    },
                    "class_type": "Image Saver Simple",
                    "_meta": {
                        "title": "Image Saver Simple"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}