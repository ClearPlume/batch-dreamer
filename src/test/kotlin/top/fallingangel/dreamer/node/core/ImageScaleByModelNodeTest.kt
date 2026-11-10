package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestUpscaler
import top.fallingangel.dreamer.TestCheckpoint
import top.fallingangel.dreamer.line.int
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class ImageScaleByModelNodeTest {
    @Test
    fun `produce correct json`() {
        val ckpt = TestCheckpoint()
        val upscaler = TestUpscaler()

        val workflow = workflow {
            checkpoint(ckpt)

            val latent = emptyLatent {
                width = int(1024)
                height = int(1536)
            }

            vaeDecode(latent.latentPort)

            val upscalerNode = upscaler(upscaler)

            imageScaleByModel {
                this.upscaler = upscalerNode.upscalerPort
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
                        "model_name": "${upscaler.value}"
                    },
                    "class_type": "UpscaleModelLoader",
                    "_meta": {
                        "title": "Load Upscale Model"
                    }
                },
                "5": {
                    "inputs": {
                        "upscale_model": [
                            "4",
                            0
                        ],
                        "image": [
                            "3",
                            0
                        ]
                    },
                    "class_type": "ImageUpscaleWithModel",
                    "_meta": {
                        "title": "Upscale Image (using Model)"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }

    @Test
    fun `convenience function produces correct json`() {
        val ckpt = TestCheckpoint()
        val upscaler = TestUpscaler()

        val workflow = workflow {
            checkpoint(ckpt)

            val latent = emptyLatent {
                width = int(1024)
                height = int(1536)
            }

            vaeDecode(latent.latentPort)

            imageScaleByModel(upscaler)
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
                        "model_name": "${upscaler.value}"
                    },
                    "class_type": "UpscaleModelLoader",
                    "_meta": {
                        "title": "Load Upscale Model"
                    }
                },
                "5": {
                    "inputs": {
                        "upscale_model": [
                            "4",
                            0
                        ],
                        "image": [
                            "3",
                            0
                        ]
                    },
                    "class_type": "ImageUpscaleWithModel",
                    "_meta": {
                        "title": "Upscale Image (using Model)"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }

    @Test
    fun `convenience function produces correct json 2`() {
        val ckpt = TestCheckpoint()
        val upscaler = TestUpscaler()

        val workflow = workflow {
            checkpoint(ckpt)

            val latent = emptyLatent {
                width = int(1024)
                height = int(1536)
            }

            val image = vaeDecode(latent.latentPort)

            imageScaleByModel(upscaler, image.imagePort)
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
                        "model_name": "${upscaler.value}"
                    },
                    "class_type": "UpscaleModelLoader",
                    "_meta": {
                        "title": "Load Upscale Model"
                    }
                },
                "5": {
                    "inputs": {
                        "upscale_model": [
                            "4",
                            0
                        ],
                        "image": [
                            "3",
                            0
                        ]
                    },
                    "class_type": "ImageUpscaleWithModel",
                    "_meta": {
                        "title": "Upscale Image (using Model)"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}