package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestCheckpoint
import top.fallingangel.dreamer.line.int
import top.fallingangel.dreamer.config.Sampler
import top.fallingangel.dreamer.config.Scheduler
import top.fallingangel.dreamer.workflow
import kotlin.random.Random
import kotlin.random.nextULong
import kotlin.test.Test

class KSamplerNodeTest {
    @Test
    fun `produce correct json`() {
        val positiveText = "positive prompt"
        val negativeText = "negative prompt"

        val ckpt = TestCheckpoint()
        val seed = Random.nextULong()

        val workflow = workflow {
            checkpoint(ckpt)
            val cuttedClip = clipLastLayer(-2)

            val positive = textEncode {
                clip = cuttedClip.clipPort
                text = positiveText
            }
            val negative = textEncode {
                clip = cuttedClip.clipPort
                text = negativeText
            }

            emptyLatent {
                width = int(1024)
                height = int(1536)
            }

            ksampler {
                this.positive = positive.conditioningPort
                this.negative = negative.conditioningPort

                this.seed = seed
                steps = 30
                cfg = 5.0
                sampler = Sampler.euler_ancestral
                scheduler = Scheduler.karras
                denoise = 1.0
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
                },
                "3": {
                    "inputs": {
                        "text": "$positiveText",
                        "clip": [
                            "2",
                            0
                        ]
                    },
                    "class_type": "CLIPTextEncode",
                    "_meta": {
                        "title": "CLIP Text Encode (Prompt)"
                    }
                },
                "4": {
                    "inputs": {
                        "text": "$negativeText",
                        "clip": [
                            "2",
                            0
                        ]
                    },
                    "class_type": "CLIPTextEncode",
                    "_meta": {
                        "title": "CLIP Text Encode (Prompt)"
                    }
                },
                "5": {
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
                "6": {
                    "inputs": {
                        "seed": $seed,
                        "steps": 30,
                        "cfg": 5.0,
                        "sampler_name": "euler_ancestral",
                        "scheduler": "karras",
                        "denoise": 1.0,
                        "model": [
                            "1",
                            0
                        ],
                        "positive": [
                            "3",
                            0
                        ],
                        "negative": [
                            "4",
                            0
                        ],
                        "latent_image": [
                            "5",
                            0
                        ]
                    },
                    "class_type": "KSampler",
                    "_meta": {
                        "title": "KSampler"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}