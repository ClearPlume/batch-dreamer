package top.fallingangel.dreamer.node.impact

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.jsonObject
import top.fallingangel.dreamer.api.json
import top.fallingangel.dreamer.config.BBoxDetector
import top.fallingangel.dreamer.config.SegmDetector
import top.fallingangel.dreamer.workflow
import kotlin.test.Test

class UltralyticsDetectorNodeTest {
    @Test
    fun `bbox produce correct json`() {
        val workflow = workflow {
            bboxDetector(BBoxDetector.face_yolov9c)
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "model_name": "bbox/face_yolov9c.pt"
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
        val workflow = workflow {
            segmDetector(SegmDetector.`person_yolov8m-seg`)
        }

        val expected = json.parseToJsonElement(
            """
            {
                "1": {
                    "inputs": {
                        "model_name": "segm/person_yolov8m-seg.pt"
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