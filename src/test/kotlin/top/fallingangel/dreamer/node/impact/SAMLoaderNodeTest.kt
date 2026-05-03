package top.fallingangel.dreamer.node.impact

import io.kotest.matchers.shouldBe
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.Sam
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class SAMLoaderNodeTest {
    @Test
    fun `produce correct json`() {
        val sam = Sam.sam_vit_b_01ec64

        val workflow = workflow {
            samLoader(sam)
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "model_name": "${sam.value}",
                        "device_mode": "AUTO"
                    },
                    "class_type": "SAMLoader",
                    "_meta": {
                        "title": "SAMLoader (Impact)"
                    }
                }
            }
        """.trimIndent()
        )

        workflow shouldBe expected
    }
}