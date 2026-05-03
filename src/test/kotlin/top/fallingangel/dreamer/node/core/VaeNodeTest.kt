package top.fallingangel.dreamer.node.core

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.Vae
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class VaeNodeTest {
    @Test
    fun `produce correct json`() {
        val vae = Vae.qwen_image_vae

        val workflow = workflow {
            vae(vae)
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "vae_name": "${vae.value}"
                    },
                    "class_type": "VAELoader",
                    "_meta": {
                        "title": "Load VAE Model"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}