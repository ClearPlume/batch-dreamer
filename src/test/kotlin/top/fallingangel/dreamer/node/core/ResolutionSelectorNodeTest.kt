package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.AspectRatio
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class ResolutionSelectorNodeTest {
    @Test
    fun `produce correct json`() {
        val workflow = workflow {
            resolutionSelector {
                aspectRatio = AspectRatio.PortraitPhoto
                megapixels = 1.5
                multiple = 16
            }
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
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}
