package top.fallingangel.dreamer.workflow.prelude

import top.fallingangel.dreamer.api.http
import top.fallingangel.dreamer.api.sendPrompt
import top.fallingangel.dreamer.line.int
import top.fallingangel.dreamer.config.CheckpointModel
import top.fallingangel.dreamer.config.Extension
import top.fallingangel.dreamer.config.Sampler
import top.fallingangel.dreamer.node.core.*
import top.fallingangel.dreamer.workflow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Suppress("DuplicatedCode")
suspend fun sdxlTest(
    name: String,
    positive: String,
    negative: String,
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

        val today = LocalDate.now()
        val month = today.plusDays(dateDelta.toLong()).format(DateTimeFormatter.ofPattern("yyyyMM"))
        val date = today.plusDays(dateDelta.toLong()).format(DateTimeFormatter.ofPattern("yyMMdd"))
        val suffix = if (suffix.isNullOrBlank()) {
            ""
        } else {
            "-$suffix"
        }

        imageSaver {
            this.name = name
            path = "C:\\Users\\15203\\ComfyUI\\output\\$month\\$date-$name$suffix"
            extension = Extension.png
        }
    }

    http.sendPrompt(workflow)
}
