package top.fallingangel.dreamer

import io.kotest.assertions.throwables.shouldThrowExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.http
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.api.sendPrompt
import top.fallingangel.dreamer.config.*
import top.fallingangel.dreamer.node.core.checkpoint
import top.fallingangel.dreamer.node.core.clipLastLayer
import top.fallingangel.dreamer.node.core.emptyLatent
import top.fallingangel.dreamer.node.core.imageSaver
import top.fallingangel.dreamer.node.core.lora
import top.fallingangel.dreamer.node.core.sampler
import top.fallingangel.dreamer.node.core.textEncode
import top.fallingangel.dreamer.node.core.vaeDecode
import top.fallingangel.dreamer.workflow.Shot
import kotlin.random.Random
import kotlin.random.nextULong
import kotlin.test.Test

class WorkflowTest {
    @Test
    fun `empty workflow produces empty json`() {
        val workflow = workflow {}
        workflow.size shouldBe 0
    }

    @Test
    fun `fails with multiple same-type ports`() {
        val illegalState = shouldThrowExactly<IllegalStateException> {
            workflow {
                checkpoint(Checkpoint.chenkinNoobXLCKXL_v05)
                checkpoint(Checkpoint.miaomiaoHarem_v195)
                lora(LoRA.`Yidhari_-_Zenless_Zone_Zero_ZZZ_-_Illustrious`)
            }
        }

        illegalState.message shouldContain "Ambiguous"
    }

    @Test
    fun `fails when port type not available`() {
        val illegalState = shouldThrowExactly<IllegalStateException> {
            workflow {
                lora(LoRA.`Yidhari_-_Zenless_Zone_Zero_ZZZ_-_Illustrious`)
            }
        }

        illegalState.message shouldContain "Model"
    }

    @Test
    fun `attach to correct port`() {
        fun jsonArray(portIndex: Int): JsonArray {
            return buildJsonArray {
                add("1")
                add(portIndex)
            }
        }

        val workflow = workflow {
            val noob = checkpoint(Checkpoint.chenkinNoobXLCKXL_v05)
            checkpoint(Checkpoint.miaomiaoHarem_v195)
            lora {
                model = noob.modelPort
                clip = noob.clipPort
                lora = LoRA.`Yidhari_-_Zenless_Zone_Zero_ZZZ_-_Illustrious`
            }
        }

        val loraInputs = workflow["3"]!!.jsonObject["inputs"]!!.jsonObject
        loraInputs["model"] shouldBe jsonArray(0)
        loraInputs["clip"] shouldBe jsonArray(1)
    }

    @Test
    fun `produce ayaka image`() {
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
            checkpoint(Checkpoint.miaomiaoHarem_v195)
            val cuttedClip = clipLastLayer(-2)

            val positive = textEncode {
                clip = cuttedClip.clipPort
                text = ayaka.positive
            }
            val negative = textEncode {
                clip = cuttedClip.clipPort
                text = ayaka.negative
            }

            emptyLatent {
                width = 1024
                height = 1536
            }

            val sampler = sampler {
                this.positive = positive.conditioningPort
                this.negative = negative.conditioningPort

                this.seed = seed
                steps = 30
                cfg = 5.0
                sampler = Sampler.EulerAncestral
                scheduler = Scheduler.Karras
                denoise = 1.0
            }

            vaeDecode {
                samples = sampler.latentPort
            }

            imageSaver {
                name = "神里绫华"
                path = "C:\\Users\\15203\\ComfyUI\\output"
                extension = Extension.PNG
            }
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "ckpt_name": "miaomiaoHarem_v195.safetensors"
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
                        "text": "kamisato ayaka (genshin impact), light blue hair, blue eyes, long hair, blunt bangs, sidelocks, mole under eye, kamisato ayaka (springbloom missive), official alternate costume, official alternate hairstyle, hair up, braid, braided hair rings, dress, blue dress, long sleeves, puffy long sleeves, collar, white collar, hat, brown headwear, hat ribbon, hat flower, pantyhose, white pantyhose, boots, brown footwear, lace-up boots, bow, back bow, hair ornament, butterfly hair ornament, hair flower, white flower, neck tassel, gold trim, simple background, blurry background, hand up, head tilt, looking at viewer, parted lips, finger to own chin, close-up, from side, face focus, soft light, warm light, masterpiece, best quality, amazing quality, high detail, ultra-detailed, very awa, newest, absurdres, very aesthetic, highres, embedding:Stable_Yogis_General_Positives_V1, embedding:Stable_Yogis_Anatomy_Positives_V1, embedding:Stable_Yogis_Realism_Positives_V1, depth of field, sharp focus, flawless skin, smooth skin, porcelain skin, realistic, photorealistic",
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
                        "text": "",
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
                },
                "7": {
                    "inputs": {
                        "samples": [
                            "6",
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
                "8": {
                    "inputs": {
                        "filename": "神里绫华",
                        "extension": "png",
                        "path": "C:\\Users\\15203\\ComfyUI\\output",
                        "lossless_webp": true,
                        "quality_jpeg_or_webp": 100,
                        "optimize_png": false,
                        "embed_workflow": false,
                        "save_workflow_as_json": false,
                        "counter": 1,
                        "time_format": "%Y-%m-%d-%H%M%S",
                        "show_preview": false,
                        "images": [
                            "7",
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

        runBlocking {
            http.sendPrompt(workflow)
        }
    }
}