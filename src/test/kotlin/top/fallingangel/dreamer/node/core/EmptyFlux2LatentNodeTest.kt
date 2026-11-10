package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.AspectRatio
import top.fallingangel.dreamer.line.int
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class EmptyFlux2LatentNodeTest {
    @Test
    fun `produce correct json with literal`() {
        val workflow = workflow {
            emptyFlux2Latent {
                width = int(1024)
                height = int(1536)
            }
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "width": 1024,
                        "height": 1536,
                        "batch_size": 1
                    },
                    "class_type": "EmptyFlux2LatentImage",
                    "_meta": {
                        "title": "Empty Flux 2 Latent"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }

    @Test
    fun `produce correct json with resolution selector`() {
        val workflow = workflow {
            val resolution = resolutionSelector {
                aspectRatio = AspectRatio.PortraitPhoto
                megapixels = 1.5
                multiple = 16
            }
            emptyFlux2Latent(resolution)
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "aspect_ratio": "2:3 (Portrait Photo)",
                        "megapixels": 1.5,
                        "multiple": 16
                    },
                    "class_type": "ResolutionSelector",
                    "_meta": {
                        "title": "Resolution Selector"
                    }
                },
                "2": {
                    "inputs": {
                        "width": [
                            "1",
                            0
                        ],
                        "height": [
                            "1",
                            1
                        ],
                        "batch_size": 1
                    },
                    "class_type": "EmptyFlux2LatentImage",
                    "_meta": {
                        "title": "Empty Flux 2 Latent"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}
