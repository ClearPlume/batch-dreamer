package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestCheckpoint
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class CheckpointNodeTest {
    @Test
    fun `produce correct json`() {
        val ckpt = TestCheckpoint()

        val workflow = workflow {
            checkpoint(ckpt)
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "ckpt_name": "${ckpt.value}"
                    },
                    "class_type": "CheckpointLoaderSimple",
                    "_meta": {
                        "title": "Load Checkpoint"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}