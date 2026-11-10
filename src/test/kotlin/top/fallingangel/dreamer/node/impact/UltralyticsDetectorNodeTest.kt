package top.fallingangel.dreamer.node.impact

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.TestSegm
import top.fallingangel.dreamer.TestBBox
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class UltralyticsDetectorNodeTest {
    @Test
    fun `bbox produce correct json`() {
        val bbox = TestBBox("bbox/test-face.pt")

        val workflow = workflow {
            bboxDetector(bbox)
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "model_name": "${bbox.value}"
                    },
                    "class_type": "UltralyticsDetectorProvider",
                    "_meta": {
                        "title": "BBoxDetectorProvider"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }

    @Test
    fun `segm produce correct json`() {
        val segm = TestSegm()

        val workflow = workflow {
            segmDetector(segm)
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "model_name": "${segm.value}"
                    },
                    "class_type": "UltralyticsDetectorProvider",
                    "_meta": {
                        "title": "SegmDetectorProvider"
                    }
                }
            }
        """.trimIndent()
        ).jsonObject

        workflow shouldBe expected
    }
}