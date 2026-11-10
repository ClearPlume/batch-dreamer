package top.fallingangel.dreamer.workflow.prelude

import top.fallingangel.dreamer.api.http
import top.fallingangel.dreamer.api.sendPrompt
import top.fallingangel.dreamer.line.int
import top.fallingangel.dreamer.config.*
import top.fallingangel.dreamer.node.core.*
import top.fallingangel.dreamer.node.impact.bboxDetector
import top.fallingangel.dreamer.node.impact.regionDetailer
import top.fallingangel.dreamer.workflow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Suppress("DuplicatedCode")
suspend fun sdxlProd(
    name: String,
    positive: String,
    negative: String,
    faceFix: String,
    handFix: String,
    ckpt: CheckpointModel,
    width: Int,
    height: Int,
    seed: ULong,
    steps: Int,
    cfg: Double,
    dateDelta: Int = 0,
    suffix: String? = null,
) {
    val sampler = Sampler.res_multistep_cfg_pp
    val scheduler = Scheduler.karras

    val today = LocalDate.now()
    val month = today.plusDays(dateDelta.toLong()).format(DateTimeFormatter.ofPattern("yyyyMM"))
    val date = today.plusDays(dateDelta.toLong()).format(DateTimeFormatter.ofPattern("yyMMdd"))
    val suffix = if (suffix.isNullOrBlank()) {
        ""
    } else {
        "-$suffix"
    }

    val workflow = workflow {
        checkpoint(ckpt)

        val positive = textEncode(positive)
        val negative = textEncode(negative)

        emptyLatent {
            this.width = int(width)
            this.height = int(height)
        }

        ksamplerSelect(sampler)

        betaScheduler {
            this.steps = steps
            alpha = 0.7
            beta = 0.85
        }

        val generateKSampler = samplerCustom {
            this.positive = positive.conditioningPort
            this.negative = negative.conditioningPort
            this.seed = seed
            this.cfg = cfg
        }

        vaeDecode(generateKSampler.latentPort)

        val faceImprove = textEncode(faceFix)
        val faceBBox = bboxDetector(BBox.face_yolov9c)

        val faceImproved = regionDetailer {
            bbox = faceBBox.bboxPort
            this.positive = faceImprove.conditioningPort
            this.negative = negative.conditioningPort
            guideSize = 1024
            maxSize = 1536
            this.seed = seed
            this.steps = 15
            this.cfg = cfg
            this.sampler = sampler
            this.scheduler = scheduler
            denoise = 0.25
            feather = 30

            bboxConfig {
                dilation = 30
            }
        }

        val handImprove = textEncode(handFix)
        val handBBox = bboxDetector(BBox.hand_yolov9c)

        val handImproved = regionDetailer {
            image = faceImproved.imagePort
            bbox = handBBox.bboxPort
            this.positive = handImprove.conditioningPort
            this.negative = negative.conditioningPort
            guideSize = 1024
            maxSize = 1536
            this.seed = seed
            this.steps = 15
            this.cfg = cfg
            this.sampler = sampler
            this.scheduler = scheduler
            denoise = 0.25
        }

        val uppedHand = imageScaleBy {
            image = handImproved.imagePort
            method = UpscaleMethod.lanczos
            scale = 2.0
        }

        val uppedHandEncoded = vaeEncode(uppedHand.imagePort)

        val hiresKSampler = ksampler {
            latent = uppedHandEncoded.latentPort
            this.positive = positive.conditioningPort
            this.negative = negative.conditioningPort

            this.seed = seed
            this.steps = 15
            this.cfg = cfg
            this.sampler = sampler
            this.scheduler = scheduler
            denoise = 0.35
        }

        val hiresImage = vaeDecode(hiresKSampler.latentPort)

        val uppedHires = imageScaleByModel(Upscaler.`4xNomos8k_atd_jpg`, hiresImage.imagePort)

        val final = imageScaleBy {
            image = uppedHires.imagePort
            method = UpscaleMethod.area
            scale = 0.5
        }

        imageSaver {
            images = final.imagePort
            this.name = name
            path = "C:\\Users\\15203\\ComfyUI\\output\\$month\\$date-$name$suffix"
            extension = Extension.png
        }
    }

    http.sendPrompt(workflow)
}