package top.fallingangel.dreamer

import io.kotest.assertions.throwables.shouldThrowExactly
import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.*
import top.fallingangel.dreamer.node.core.*
import top.fallingangel.dreamer.node.impact.bboxDetector
import top.fallingangel.dreamer.node.impact.regionDetailer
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

        illegalState.message shouldBe "Ambiguous <class top.fallingangel.dreamer.line.ModelPort> port: 2 available, use explicit reference"
    }

    @Test
    fun `fails when port type not available`() {
        val illegalState = shouldThrowExactly<IllegalStateException> {
            workflow {
                lora(LoRA.`Yidhari_-_Zenless_Zone_Zero_ZZZ_-_Illustrious`)
            }
        }

        illegalState.message shouldBe "No available <class top.fallingangel.dreamer.line.ModelPort> port for 'model'"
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

            val ksampler = ksampler {
                this.positive = positive.conditioningPort
                this.negative = negative.conditioningPort

                this.seed = seed
                steps = 30
                cfg = 5.0
                sampler = Sampler.euler_ancestral
                scheduler = Scheduler.karras
                denoise = 1.0
            }

            vaeDecode(ksampler.latentPort)

            imageSaver {
                name = "神里绫华"
                path = "C:\\Users\\15203\\ComfyUI\\output"
                extension = Extension.png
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
                        "text": "embedding:Stable_Yogis_General_Positives_V1\nembedding:Stable_Yogis_Anatomy_Positives_V1\nembedding:Stable_Yogis_Realism_Positives_V1\nembedding:lazypos, embedding:lazyreal, realistic, photorealistic, subsurface scattering, sharp focus, depth of field\n\nkamisato ayaka (genshin impact), light blue hair, blue eyes, long hair, blunt bangs, sidelocks, mole under eye\n\nlooking at viewer, parted lips, finger to own chin\n\nkamisato ayaka (springbloom missive), official alternate costume, official alternate hairstyle, hair up, braid, braided hair rings, dress, blue dress, long sleeves, puffy long sleeves, collar, white collar, hat, brown headwear, hat ribbon, hat flower, pantyhose, white pantyhose, boots, brown footwear, lace-up boots, bow, back bow, hair ornament, butterfly hair ornament, hair flower, white flower, neck tassel, gold trim\n\nsimple background, blurry background\n\nhand up, head tilt\n\nsoft light, warm light\n\nclose-up, from side, face focus",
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
                        "text": "embedding:Stable_Yogis_General_Negatives_V1-neg\nembedding:Stable_Yogis_Anatomy_Negatives_V1-neg\nembedding:Stable_Yogis_Realism_Negatives_V1-neg\nembedding:lazyneg, embedding:lazyhand, embedding:lazywet\n\n",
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
    }

    @Test
    fun `produce ayaka image with full workflow`() {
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
        val cfg = 5.0
        val sampler = Sampler.euler_ancestral
        val scheduler = Scheduler.karras

        val workflow = workflow {
            checkpoint(Checkpoint.miaomiaoHarem_v195)

            val positive = textEncode(ayaka.positive)
            val negative = textEncode(ayaka.negative)

            emptyLatent {
                width = 1024
                height = 1536
            }

            val generateKSampler = ksampler {
                this.positive = positive.conditioningPort
                this.negative = negative.conditioningPort

                this.seed = seed
                steps = 30
                this.cfg = cfg
                this.sampler = sampler
                this.scheduler = scheduler
                denoise = 1.0
            }

            vaeDecode(generateKSampler.latentPort)

            val faceImprove = textEncode(ayaka.faceFix)
            val faceBBox = bboxDetector(BBox.face_yolov9c)

            val faceImproved = regionDetailer {
                bbox = faceBBox.bboxPort
                this.positive = faceImprove.conditioningPort
                this.negative = negative.conditioningPort
                guideSize = 1024
                maxSize = 1536
                this.seed = seed
                steps = 15
                this.cfg = cfg
                this.sampler = sampler
                this.scheduler = scheduler
                denoise = 0.3
                feather = 30

                bboxConfig {
                    dilation = 30
                }
            }

            val handImprove = textEncode(ayaka.handFix)
            val handBBox = bboxDetector(BBox.hand_yolov9c)

            val handImproved = regionDetailer {
                image = faceImproved.imagePort
                bbox = handBBox.bboxPort
                this.positive = handImprove.conditioningPort
                this.negative = negative.conditioningPort
                guideSize = 1024
                maxSize = 1536
                this.seed = seed
                steps = 15
                this.cfg = cfg
                this.sampler = sampler
                this.scheduler = scheduler
                denoise = 0.3
            }

            val uppedHand = imageScaleBy {
                image = handImproved.imagePort
                method = UpscaleMethod.lanczos
                scale = 2.0
            }

            val uppedHandEncoded = vaeEncode(uppedHand.imagePort)

            val hiresKSampler = ksampler {
                latent = uppedHandEncoded.latentPort
                this.positive = positive.conditioningPort
                this.negative = negative.conditioningPort

                this.seed = seed
                steps = 15
                this.cfg = cfg
                this.sampler = sampler
                this.scheduler = scheduler
                denoise = 0.35
            }

            val hiresImage = vaeDecode(hiresKSampler.latentPort)

            val uppedHires = imageScaleByModel(Upscaler.`4x-UltraSharp`, hiresImage.imagePort)

            val final = imageScaleBy {
                image = uppedHires.imagePort
                method = UpscaleMethod.area
                scale = 0.5
            }

            imageSaver {
                images = final.imagePort
                name = "神里绫华"
                path = "C:\\Users\\15203\\ComfyUI\\output"
                extension = Extension.png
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
                        "text": "embedding:Stable_Yogis_General_Positives_V1\nembedding:Stable_Yogis_Anatomy_Positives_V1\nembedding:Stable_Yogis_Realism_Positives_V1\nembedding:lazypos, embedding:lazyreal, realistic, photorealistic, subsurface scattering, sharp focus, depth of field\n\nkamisato ayaka (genshin impact), light blue hair, blue eyes, long hair, blunt bangs, sidelocks, mole under eye\n\nlooking at viewer, parted lips, finger to own chin\n\nkamisato ayaka (springbloom missive), official alternate costume, official alternate hairstyle, hair up, braid, braided hair rings, dress, blue dress, long sleeves, puffy long sleeves, collar, white collar, hat, brown headwear, hat ribbon, hat flower, pantyhose, white pantyhose, boots, brown footwear, lace-up boots, bow, back bow, hair ornament, butterfly hair ornament, hair flower, white flower, neck tassel, gold trim\n\nsimple background, blurry background\n\nhand up, head tilt\n\nsoft light, warm light\n\nclose-up, from side, face focus",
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
                        "text": "embedding:Stable_Yogis_General_Negatives_V1-neg\nembedding:Stable_Yogis_Anatomy_Negatives_V1-neg\nembedding:Stable_Yogis_Realism_Negatives_V1-neg\nembedding:lazyneg, embedding:lazyhand, embedding:lazywet\n\n",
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
                "4": {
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
                "5": {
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
                            "2",
                            0
                        ],
                        "negative": [
                            "3",
                            0
                        ],
                        "latent_image": [
                            "4",
                            0
                        ]
                    },
                    "class_type": "KSampler",
                    "_meta": {
                        "title": "KSampler"
                    }
                },
                "6": {
                    "inputs": {
                        "samples": [
                            "5",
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
                "7": {
                    "inputs": {
                        "text": "embedding:Stable_Yogis_General_Positives_V1\nembedding:Stable_Yogis_Anatomy_Positives_V1\nembedding:Stable_Yogis_Realism_Positives_V1\nembedding:lazypos, embedding:lazyreal, realistic, photorealistic, subsurface scattering, sharp focus, depth of field\n\ndetailed face, beautiful eyes\n\nkamisato ayaka (genshin impact), light blue hair, blue eyes, long hair, blunt bangs, sidelocks, mole under eye\n\nlooking at viewer, parted lips, finger to own chin\n\nsoft light, warm light",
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
                "8": {
                    "inputs": {
                        "model_name": "bbox/face_yolov9c.pt"
                    },
                    "class_type": "UltralyticsDetectorProvider",
                    "_meta": {
                        "title": "BBoxDetectorProvider"
                    }
                },
                "9": {
                    "inputs": {
                        "image": [
                            "6",
                            0
                        ],
                        "model": [
                            "1",
                            0
                        ],
                        "clip": [
                            "1",
                            1
                        ],
                        "vae": [
                            "1",
                            2
                        ],
                        "positive": [
                            "7",
                            0
                        ],
                        "negative": [
                            "3",
                            0
                        ],
                        "bbox_detector": [
                            "8",
                            0
                        ],
                        "guide_size": 1024,
                        "guide_size_for": true,
                        "max_size": 1536,
                        "seed": $seed,
                        "steps": 15,
                        "cfg": 5.0,
                        "sampler_name": "euler_ancestral",
                        "scheduler": "karras",
                        "denoise": 0.3,
                        "feather": 30,
                        "noise_mask": true,
                        "force_inpaint": true,
                        "bbox_threshold": 0.5,
                        "bbox_dilation": 30,
                        "bbox_crop_factor": 3.0,
                        "sam_detection_hint": "center-1",
                        "sam_dilation": 0,
                        "sam_threshold": 0.93,
                        "sam_bbox_expansion": 0,
                        "sam_mask_hint_threshold": 0.7,
                        "sam_mask_hint_use_negative": "False",
                        "drop_size": 10,
                        "wildcard": "",
                        "cycle": 1,
                        "inpaint_model": false,
                        "noise_mask_feather": 20,
                        "tiled_encode": false,
                        "tiled_decode": false
                    },
                    "class_type": "FaceDetailer",
                    "_meta": {
                        "title": "FaceDetailer"
                    }
                },
                "10": {
                    "inputs": {
                        "text": "embedding:Stable_Yogis_General_Positives_V1\nembedding:Stable_Yogis_Anatomy_Positives_V1\nembedding:Stable_Yogis_Realism_Positives_V1\nembedding:lazypos, embedding:lazyreal, realistic, photorealistic, subsurface scattering, sharp focus, depth of field\n\nperfect hands, delicate fingers\n\nsoft light, warm light",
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
                "11": {
                    "inputs": {
                        "model_name": "bbox/hand_yolov9c.pt"
                    },
                    "class_type": "UltralyticsDetectorProvider",
                    "_meta": {
                        "title": "BBoxDetectorProvider"
                    }
                },
                "12": {
                    "inputs": {
                        "image": [
                            "9",
                            0
                        ],
                        "model": [
                            "1",
                            0
                        ],
                        "clip": [
                            "1",
                            1
                        ],
                        "vae": [
                            "1",
                            2
                        ],
                        "positive": [
                            "10",
                            0
                        ],
                        "negative": [
                            "3",
                            0
                        ],
                        "bbox_detector": [
                            "11",
                            0
                        ],
                        "guide_size": 1024,
                        "guide_size_for": true,
                        "max_size": 1536,
                        "seed": $seed,
                        "steps": 15,
                        "cfg": 5.0,
                        "sampler_name": "euler_ancestral",
                        "scheduler": "karras",
                        "denoise": 0.3,
                        "feather": 5,
                        "noise_mask": true,
                        "force_inpaint": true,
                        "bbox_threshold": 0.5,
                        "bbox_dilation": 10,
                        "bbox_crop_factor": 3.0,
                        "sam_detection_hint": "center-1",
                        "sam_dilation": 0,
                        "sam_threshold": 0.93,
                        "sam_bbox_expansion": 0,
                        "sam_mask_hint_threshold": 0.7,
                        "sam_mask_hint_use_negative": "False",
                        "drop_size": 10,
                        "wildcard": "",
                        "cycle": 1,
                        "inpaint_model": false,
                        "noise_mask_feather": 20,
                        "tiled_encode": false,
                        "tiled_decode": false
                    },
                    "class_type": "FaceDetailer",
                    "_meta": {
                        "title": "FaceDetailer"
                    }
                },
                "13": {
                    "inputs": {
                        "image": [
                            "12",
                            0
                        ],
                        "upscale_method": "lanczos",
                        "scale_by": 2.0
                    },
                    "class_type": "ImageScaleBy",
                    "_meta": {
                        "title": "Upscale Image By"
                    }
                },
                "14": {
                    "inputs": {
                        "pixels": [
                            "13",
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
                },
                "15": {
                    "inputs": {
                        "seed": $seed,
                        "steps": 15,
                        "cfg": 5.0,
                        "sampler_name": "euler_ancestral",
                        "scheduler": "karras",
                        "denoise": 0.35,
                        "model": [
                            "1",
                            0
                        ],
                        "positive": [
                            "2",
                            0
                        ],
                        "negative": [
                            "3",
                            0
                        ],
                        "latent_image": [
                            "14",
                            0
                        ]
                    },
                    "class_type": "KSampler",
                    "_meta": {
                        "title": "KSampler"
                    }
                },
                "16": {
                    "inputs": {
                        "samples": [
                            "15",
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
                "17": {
                    "inputs": {
                        "model_name": "4x-UltraSharp.pth"
                    },
                    "class_type": "UpscaleModelLoader",
                    "_meta": {
                        "title": "Load Upscale Model"
                    }
                },
                "18": {
                    "inputs": {
                        "upscale_model": [
                            "17",
                            0
                        ],
                        "image": [
                            "16",
                            0
                        ]
                    },
                    "class_type": "ImageUpscaleWithModel",
                    "_meta": {
                        "title": "Upscale Image (using Model)"
                    }
                },
                "19": {
                    "inputs": {
                        "image": [
                            "18",
                            0
                        ],
                        "upscale_method": "area",
                        "scale_by": 0.5
                    },
                    "class_type": "ImageScaleBy",
                    "_meta": {
                        "title": "Upscale Image By"
                    }
                },
                "20": {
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
                            "19",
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