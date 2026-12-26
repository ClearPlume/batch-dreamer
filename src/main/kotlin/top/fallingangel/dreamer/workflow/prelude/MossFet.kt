package top.fallingangel.dreamer.workflow.prelude

import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.api.http
import top.fallingangel.dreamer.api.sendPrompt
import top.fallingangel.dreamer.config.*
import top.fallingangel.dreamer.line.ModelPort
import top.fallingangel.dreamer.node.core.*
import top.fallingangel.dreamer.node.impact.RegionDetailerNode
import top.fallingangel.dreamer.node.impact.bboxDetector
import top.fallingangel.dreamer.node.impact.regionDetailer
import top.fallingangel.dreamer.workflow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * @param skipLayerGuidance 为 null 时不挂 SLG
 * @param upscaler 为 null 时不超分（测试出图）
 */
@Suppress("DuplicatedCode")
suspend fun mossFet(
    name: String,
    unet: UNet,
    positive: String,
    faceImprove: String,
    negative: String,
    steps: Int,
    cfg: Double,
    sampler: Sampler,
    scheduler: Scheduler,
    aspectRatio: AspectRatio,
    megapixels: Double,
    seed: ULong,
    faceImprover: (Workflow.(ModelPort) -> RegionDetailerNode)? = {
        val bboxDetector = bboxDetector(BBox.face_yolov9c)
        val faceImprove = textEncode(faceImprove)
        val negative = textEncode(negative)

        regionDetailer {
            model = it
            bbox = bboxDetector.bboxPort
            this.positive = faceImprove.conditioningPort
            this.negative = negative.conditioningPort
            guideSize = 1024
            maxSize = 1536
            this.seed = seed
            this.steps = 10
            this.cfg = cfg
            this.sampler = sampler
            this.scheduler = scheduler
            denoise = 0.35
            feather = 5

            bboxConfig {
                dilation = 10
            }
        }
    },
    upscaler: Upscaler? = Upscaler.`4xNomos8k_atd_jpg`,
    shift: Double = 5.0,
    skipLayerGuidance: (SkipLayerGuidanceNode.() -> Unit)? = {
        singleLayers = listOf(22, 24, 26)
        endPercent = 0.4
    },
    dateDelta: Int = 0,
    suffix: String? = null,
) {
    val workflow = workflow {
        unet(unet)
        val turboModel = lora(LoRA.moss_sft_turbo_v1_comfy_fused_qkv)

        val aniReal = lora {
            model = turboModel.modelPort
            lora = LoRA.anireal_moss_lora_v1
            strength = 0.8
        }

        val clip = clip {
            clip = Clip.qwen3_5_9b_int8_convrot
            type = ClipMode.moss_image
        }
        vae(Vae.`flux2-vae`)

        val auraFlow = auraFlow {
            this.model = aniReal.modelPort
            this.shift = shift
        }
        val model = skipLayerGuidance?.let { block ->
            skipLayerGuidance {
                this.model = auraFlow.modelPort
                block()
            }.modelPort
        } ?: auraFlow.modelPort

        val positive = textEncode {
            text = positive
            this.clip = clip.clipPort
        }
        val negative = textEncode {
            text = negative
            this.clip = clip.clipPort
        }

        val resolution = resolutionSelector {
            this.aspectRatio = aspectRatio
            this.megapixels = megapixels
            multiple = 16
        }
        emptyFlux2Latent(resolution)

        val generateKSampler = ksampler {
            this.model = model
            this.positive = positive.conditioningPort
            this.negative = negative.conditioningPort
            this.seed = seed
            this.steps = steps
            this.cfg = cfg
            this.sampler = sampler
            this.scheduler = scheduler
        }

        val decode = vaeDecode(generateKSampler.latentPort)
        val face = faceImprover?.invoke(this, model)?.imagePort ?: decode.imagePort
        val image = upscaler?.let { imageScaleByModel(it, face).imagePort } ?: face

        val today = LocalDate.now()
        val month = today.plusDays(dateDelta.toLong()).format(DateTimeFormatter.ofPattern("yyyyMM"))
        val date = today.plusDays(dateDelta.toLong()).format(DateTimeFormatter.ofPattern("yyMMdd"))
        val suffix = if (suffix.isNullOrBlank()) {
            ""
        } else {
            "-$suffix"
        }

        imageSaver {
            images = image
            this.name = "$name$suffix"
            path = "C:\\Users\\15203\\ComfyUI\\output\\$month\\$date-$name"
            extension = Extension.png
        }
    }

    http.sendPrompt(workflow)
}
