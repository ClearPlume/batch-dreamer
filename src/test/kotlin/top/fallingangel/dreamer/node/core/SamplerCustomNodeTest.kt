package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestCheckpoint
import top.fallingangel.dreamer.line.int
import top.fallingangel.dreamer.config.Sampler
import top.fallingangel.dreamer.workflow
import kotlin.random.Random
import kotlin.random.nextULong
import kotlin.test.Test

class SamplerCustomNodeTest {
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
                this.clip = cuttedClip.clipPort
                text = positiveText
            }

            val negative = textEncode {
                this.clip = cuttedClip.clipPort
                text = negativeText
            }

            emptyLatent {
                width = int(1024)
                height = int(1536)
            }

            ksamplerSelect(Sampler.res_multistep_cfg_pp)

            betaScheduler {
                steps = 60
                alpha = 0.7
                beta = 0.85
            }

            samplerCustom {
                this.positive = positive.conditioningPort
                this.negative = negative.conditioningPort
                this.seed = seed
                cfg = 0.5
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
                        "sampler_name": "res_multistep_cfg_pp"
                    },
                    "class_type": "KSamplerSelect",
                    "_meta": {
                        "title": "KSamplerSelect"
                    }
                },
                "7": {
                    "inputs": {
                        "model": [
                            "1",
                            0
                        ],
                        "steps": 60,
                        "alpha": 0.7,
                        "beta": 0.85
                    },
                    "class_type": "BetaSamplingScheduler",
                    "_meta": {
                        "title": "BetaSamplingScheduler"
                    }
                },
                "8": {
                    "inputs": {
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
                        "sampler": [
                            "6",
                            0
                        ],
                        "sigmas": [
                            "7",
                            0
                        ],
                        "latent_image": [
                            "5",
                            0
                        ],
                        "add_noise": true,
                        "noise_seed": $seed,
                        "cfg": 0.5
                    },
                    "class_type": "SamplerCustom",
                    "_meta": {
                        "title": "SamplerCustom"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}