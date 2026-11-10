package top.fallingangel.dreamer.node.impact

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestSegm
import top.fallingangel.dreamer.TestSam
import top.fallingangel.dreamer.TestCheckpoint
import top.fallingangel.dreamer.TestBBox
import top.fallingangel.dreamer.line.int
import top.fallingangel.dreamer.config.*
import top.fallingangel.dreamer.node.core.*
import top.fallingangel.dreamer.workflow
import kotlin.random.Random
import kotlin.random.nextULong
import kotlin.test.Test

class RegionDetailerNodeTest {
    @Test
    fun `produce correct json`() {
        val ckpt = TestCheckpoint()
        val seed = Random.nextULong()
        val bbox = TestBBox("bbox/test-face.pt")
        val segm = TestSegm()
        val sam = TestSam()

        val workflow = workflow {
            checkpoint(ckpt)

            val positive = textEncode("")
            val negative = textEncode("")

            emptyLatent {
                width = int(1024)
                height = int(1536)
            }

            val ksampler = ksampler {
                this.positive = positive.conditioningPort
                this.negative = negative.conditioningPort

                sampler = Sampler.euler_ancestral
                scheduler = Scheduler.karras
                steps = 20
                cfg = 1.0
                this.seed = seed
                denoise = 1.0
            }

            vaeDecode(ksampler.latentPort)

            bboxDetector(bbox)

            segmDetector(segm)

            samLoader(sam)

            regionDetailer {
                this.seed = seed
                sampler = Sampler.euler_ancestral
                scheduler = Scheduler.karras

                this.positive = positive.conditioningPort
                this.negative = negative.conditioningPort

                bboxConfig {
                    threshold = 0.5
                    dilation = 30
                    cropFactor = 3.0
                }

                samConfig {
                    hintPattern = SamHintPattern.`mask-area`
                    dilation = 30
                    threshold = 0.9
                    bboxExpansion = 10
                    maskHintThreshold = 0.5
                    maskHintUseNegative = NegativeHintSource.False
                }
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
                        "text": "",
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
                        "text": "",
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
                        "steps": 20,
                        "cfg": 1.0,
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
                        "model_name": "${bbox.value}"
                    },
                    "class_type": "UltralyticsDetectorProvider",
                    "_meta": {
                        "title": "BBoxDetectorProvider"
                    }
                },
                "8": {
                    "inputs": {
                        "model_name": "${segm.value}"
                    },
                    "class_type": "UltralyticsDetectorProvider",
                    "_meta": {
                        "title": "SegmDetectorProvider"
                    }
                },
                "9": {
                    "inputs": {
                        "model_name": "${sam.value}",
                        "device_mode": "AUTO"
                    },
                    "class_type": "SAMLoader",
                    "_meta": {
                        "title": "SAMLoader (Impact)"
                    }
                },
                "10": {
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
                            "2",
                            0
                        ],
                        "negative": [
                            "3",
                            0
                        ],
                        "bbox_detector": [
                            "7",
                            0
                        ],
                        "sam_model_opt": [
                            "9",
                            0
                        ],
                        "segm_detector_opt": [
                            "8",
                            1
                        ],
                        "guide_size": 512,
                        "guide_size_for": true,
                        "max_size": 1024,
                        "seed": $seed,
                        "steps": 20,
                        "cfg": 8.0,
                        "sampler_name": "euler_ancestral",
                        "scheduler": "karras",
                        "denoise": 0.5,
                        "feather": 5,
                        "noise_mask": true,
                        "force_inpaint": true,
                        "bbox_threshold": 0.5,
                        "bbox_dilation": 30,
                        "bbox_crop_factor": 3.0,
                        "sam_detection_hint": "mask-area",
                        "sam_dilation": 30,
                        "sam_threshold": 0.9,
                        "sam_bbox_expansion": 10,
                        "sam_mask_hint_threshold": 0.5,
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
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}