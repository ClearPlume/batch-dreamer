package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.Upscaler
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class UpscalerNodeTest {
    @Test
    fun `produce correct json`() {
        val upscaler = Upscaler.`4x-UltraSharp`

        val workflow = workflow {
            upscaler(upscaler)
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "model_name": "${upscaler.value}"
                    },
                    "class_type": "UpscaleModelLoader",
                    "_meta": {
                        "title": "Load Upscale Model"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}