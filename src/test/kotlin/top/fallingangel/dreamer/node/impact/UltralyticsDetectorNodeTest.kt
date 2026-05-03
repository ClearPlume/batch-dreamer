package top.fallingangel.dreamer.node.impact

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.BBox
import top.fallingangel.dreamer.config.Segm
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class UltralyticsDetectorNodeTest {
    @Test
    fun `bbox produce correct json`() {
        val bbox = BBox.face_yolov9c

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
        val segm = Segm.`person_yolov8m-seg`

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