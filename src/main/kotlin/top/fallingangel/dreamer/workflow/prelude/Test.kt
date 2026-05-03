package top.fallingangel.dreamer.workflow.prelude

import top.fallingangel.dreamer.api.http
import top.fallingangel.dreamer.api.sendPrompt
import top.fallingangel.dreamer.config.Checkpoint
import top.fallingangel.dreamer.config.Extension
import top.fallingangel.dreamer.config.Sampler
import top.fallingangel.dreamer.config.config
import top.fallingangel.dreamer.node.core.*
import top.fallingangel.dreamer.workflow
import top.fallingangel.dreamer.workflow.Shot
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Suppress("DuplicatedCode")
suspend fun test(
    name: String,
    shot: Shot,
    ckpt: Checkpoint,
    width: Int,
    height: Int,
    seed: ULong,
    steps: Int,
    cfg: Double? = null,
    dateDelta: Int = 0,
    suffix: String? = null,
) {
    val cfg = cfg ?: ckpt.config.cfg
    val sampler = Sampler.res_multistep_cfg_pp

    val workflow = workflow {
        checkpoint(ckpt)

        val positive = textEncode(ckpt.config.positiveOf(shot))
        val negative = textEncode(ckpt.config.negativeOf(shot))

        emptyLatent {
            this.width = width
            this.height = height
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
