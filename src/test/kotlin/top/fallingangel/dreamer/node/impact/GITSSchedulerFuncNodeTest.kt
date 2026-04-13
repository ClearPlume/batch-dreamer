package top.fallingangel.dreamer.node.impact

import io.kotest.matchers.shouldBe
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class GITSSchedulerFuncNodeTest {
    @Test
    fun `produce correct json`() {
        val workflow = workflow {
            gitsSchedulerFunx()
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "coeff": 1.2,
                        "denoise": 1.0
                    },
                    "class_type": "GITSSchedulerFuncProvider",
                    "_meta": {
                        "title": "GITSScheduler Func Provider"
                    }
                }
            }
        """.trimIndent()
        )

        workflow shouldBe expected
    }
}