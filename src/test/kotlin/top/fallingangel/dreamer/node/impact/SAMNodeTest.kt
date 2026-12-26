package top.fallingangel.dreamer.node.impact

import io.kotest.matchers.shouldBe
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestSam
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class SAMNodeTest {
    @Test
    fun `produce correct json`() {
        val sam = TestSam()

        val workflow = workflow {
            sam(sam)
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
