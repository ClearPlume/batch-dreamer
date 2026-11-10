package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestUNet
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class SkipLayerGuidanceNodeTest {
    @Test
    fun `produce correct json`() {
        val unet = TestUNet()

        val workflow = workflow {
            unet(unet)
            skipLayerGuidance {
                singleLayers = listOf(22)
                endPercent = 0.4
            }
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "unet_name": "${unet.value}",
                        "weight_dtype": "default"
                    },
                    "class_type": "UNETLoader",
                    "_meta": {
                        "title": "Load Diffusion Model"
                    }
                },
                "2": {
                    "inputs": {
                        "double_layers": "",
                        "single_layers": "22",
                        "start_percent": 0.0,
                        "end_percent": 0.4,
                        "model": [
                            "1",
                            0
                        ]
                    },
                    "class_type": "SkipLayerGuidanceDiTSimple",
                    "_meta": {
                        "title": "SkipLayerGuidanceDiTSimple"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}
