package top.fallingangel.dreamer.workflow.prelude

import top.fallingangel.dreamer.api.http
import top.fallingangel.dreamer.api.sendPrompt
import top.fallingangel.dreamer.config.Checkpoint
import top.fallingangel.dreamer.config.Extension
import top.fallingangel.dreamer.config.Sampler
import top.fallingangel.dreamer.config.Scheduler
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
    cfg: Double,
    sampler: Sampler,
    scheduler: Scheduler,
    dateDelta: Int = 0,
    suffix: String? = null,
) {
    val workflow = workflow {
        checkpoint(ckpt)

        val positive = textEncode(shot.positive)
        val negative = textEncode(shot.negative)

        emptyLatent {
            this.width = width
            this.height = height
        }

        val generateKSampler = ksampler {
            this.positive = positive.conditioningPort
            this.negative = negative.conditioningPort

            this.seed = seed
            this.steps = steps
            this.cfg = cfg
            this.sampler = sampler
            this.scheduler = scheduler
            denoise = 1.0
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
