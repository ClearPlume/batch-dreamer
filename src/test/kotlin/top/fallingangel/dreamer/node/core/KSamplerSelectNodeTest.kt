package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.Sampler
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class KSamplerSelectNodeTest {
    @Test
    fun `produce correct json`() {
        val workflow = workflow {
            ksamplerSelect(Sampler.euler_ancestral)
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "sampler_name": "euler_ancestral"
                    },
                    "class_type": "KSamplerSelect",
                    "_meta": {
                        "title": "KSamplerSelect"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}