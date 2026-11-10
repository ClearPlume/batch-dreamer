package top.fallingangel.dreamer.workflow.prelude

import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.api.http
import top.fallingangel.dreamer.api.sendPrompt
import top.fallingangel.dreamer.config.Clip
import top.fallingangel.dreamer.config.Extension
import top.fallingangel.dreamer.config.Sampler
import top.fallingangel.dreamer.config.Upscaler
import top.fallingangel.dreamer.line.int
import top.fallingangel.dreamer.node.core.*
import top.fallingangel.dreamer.workflow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * @param upscaler 为 null 时不超分（测试出图）
 */
@Suppress("DuplicatedCode")
suspend fun anima(
    name: String,
    modelLoader: Workflow.() -> Unit,
    positive: String,
    negative: String,
    steps: Int,
    cfg: Double,
    schedulerLoader: Workflow.(Int) -> Unit,
    sampler: Sampler,
    width: Int,
    height: Int,
    seed: ULong,
    upscaler: Upscaler? = Upscaler.`4xNomos8k_atd_jpg`,
    dateDelta: Int = 0,
    suffix: String? = null,
) {
    val workflow = workflow {
        modelLoader()

        // val lora = lora(LoRA.Genshin_Impact_Nicole)
        val clip = clip(Clip.qwen_3_06b_base)

        val positive = textEncode {
            text = positive
            this.clip = clip.clipPort
        }
        val negative = textEncode {
            text = negative
            this.clip = clip.clipPort
        }

        emptyLatent {
            this.width = int(width)
            this.height = int(height)
        }

        ksamplerSelect(sampler)

        schedulerLoader(steps)

        val generateKSampler = samplerCustom {
            // model = lora.modelPort
            this.positive = positive.conditioningPort
            this.negative = negative.conditioningPort
            this.seed = seed
            this.cfg = cfg
        }

        val decode = vaeDecode(generateKSampler.latentPort)
        val image = upscaler?.let { imageScaleByModel(it).imagePort } ?: decode.imagePort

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
