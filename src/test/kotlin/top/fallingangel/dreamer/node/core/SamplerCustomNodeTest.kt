package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.Checkpoint
import top.fallingangel.dreamer.config.Sampler
import top.fallingangel.dreamer.workflow
import top.fallingangel.dreamer.workflow.Shot
import kotlin.random.Random
import kotlin.random.nextULong
import kotlin.test.Test

class SamplerCustomNodeTest {
    @Test
    fun `produce correct json`() {
        val ayaka = Shot(
            profile = "kamisato ayaka (genshin impact), light blue hair, blue eyes, long hair, blunt bangs, sidelocks, mole under eye",
            faceOverlay = "looking at viewer, parted lips, finger to own chin",
            body = "kamisato ayaka (springbloom missive), official alternate costume, official alternate hairstyle, hair up, braid, braided hair rings, dress, blue dress, long sleeves, puffy long sleeves, collar, white collar, hat, brown headwear, hat ribbon, hat flower, pantyhose, white pantyhose, boots, brown footwear, lace-up boots, bow, back bow, hair ornament, butterfly hair ornament, hair flower, white flower, neck tassel, gold trim",
            scene = "simple background, blurry background",
            pose = "hand up, head tilt",
            framing = "close-up, from side, face focus",
            lighting = "soft light, warm light"
        )

        val seed = Random.nextULong()

        val workflow = workflow {
            checkpoint(Checkpoint.miaomiaoAnimeReality_ckn10)

            val cuttedClip = clipLastLayer(-2)

            val positive = textEncode {
                this.clip = cuttedClip.clipPort
                text = ayaka.positive
            }

            val negative = textEncode {
                this.clip = cuttedClip.clipPort
                text = ayaka.negative
            }

            emptyLatent {
                width = 1024
                height = 1536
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
                        "ckpt_name": "miaomiaoAnimeReality_ckn10.safetensors"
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
                        "text": "embedding:Stable_Yogis_General_Positives_V1\nembedding:Stable_Yogis_Anatomy_Positives_V1\nembedding:Stable_Yogis_Realism_Positives_V1\nrealistic, photorealistic, subsurface scattering, sharp focus, depth of field\n\nkamisato ayaka (genshin impact), light blue hair, blue eyes, long hair, blunt bangs, sidelocks, mole under eye\n\nlooking at viewer, parted lips, finger to own chin\n\nkamisato ayaka (springbloom missive), official alternate costume, official alternate hairstyle, hair up, braid, braided hair rings, dress, blue dress, long sleeves, puffy long sleeves, collar, white collar, hat, brown headwear, hat ribbon, hat flower, pantyhose, white pantyhose, boots, brown footwear, lace-up boots, bow, back bow, hair ornament, butterfly hair ornament, hair flower, white flower, neck tassel, gold trim\n\nsimple background, blurry background\n\nhand up, head tilt\n\nsoft light, warm light\n\nclose-up, from side, face focus",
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
                        "text": "embedding:Stable_Yogis_General_Negatives_V1-neg\nembedding:Stable_Yogis_Anatomy_Negatives_V1-neg\nembedding:Stable_Yogis_Realism_Negatives_V1-neg\n\n",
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