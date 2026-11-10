package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestUNet
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class UNetNodeTest {
    @Test
    fun `produce correct json`() {
        val unet = TestUNet()

        val workflow = workflow {
            unet(unet)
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
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}