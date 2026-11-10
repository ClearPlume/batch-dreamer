package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestClip
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class ClipNodeTest {
    @Test
    fun `produce correct json`() {
        val clip = TestClip()

        val workflow = workflow {
            clip(clip)
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "clip_name": "${clip.value}",
                        "type": "stable_diffusion",
                        "device": "default"
                    },
                    "class_type": "CLIPLoader",
                    "_meta": {
                        "title": "Load Clip"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}
