package top.fallingangel.dreamer.config

import top.fallingangel.dreamer.workflow.Shot

data class ModelConfig(
    val clipSkip: Int?,
    val cfg: Double,
    val positiveOf: Shot.() -> String,
    val negativeOf: Shot.() -> String,
    val faceFixOf: Shot.() -> String,
    val handFixOf: Shot.() -> String,
)

fun assemble(vararg parts: String) = parts.filter(String::isNotBlank).joinToString("\n\n")

fun assemble(vararg embeddings: Embedding = emptyArray()) = embeddings.joinToString(transform = Embedding::value)

val Checkpoint.config: ModelConfig
    get() {
        val qualityEmbeddings = assemble(
            Embedding.Stable_Yogis_General_Positives_V1,
            Embedding.Stable_Yogis_Anatomy_Positives_V1,
            Embedding.Stable_Yogis_Realism_Positives_V1,
            Embedding.lazypos, Embedding.lazyreal,
        )

        val negativeEmbeddings = assemble(
            Embedding.`Stable_Yogis_General_Negatives_V1-neg`,
            Embedding.`Stable_Yogis_Anatomy_Negatives_V1-neg`,
            Embedding.`Stable_Yogis_Realism_Negatives_V1-neg`,
            Embedding.lazyneg, Embedding.lazyhand, Embedding.lazywet,
        )

        return when (this) {
            Checkpoint.waiIllustriousSDXL_v170 -> {
                val quality = """
                    $qualityEmbeddings
                    masterpiece, best quality, amazing quality
                """.trimIndent()

                val negative = """
                    $negativeEmbeddings
                    bad quality, worst quality, worst detail, sketch
                """.trimIndent()

                ModelConfig(
                    clipSkip = -2,
                    cfg = 0.6,
                    positiveOf = { assemble(profile, faceOverlay, body, handOverlay, scene, pose, lighting, framing, quality) },
                    negativeOf = { assemble(customNegative, negative) },
                    faceFixOf = { assemble(profile, faceOverlay, lighting, quality, faceImprove) },
                    handFixOf = { assemble(handImprove, lighting, quality) },
                )
            }

            Checkpoint.miaomiaoHarem_v20 -> {
                val quality = """
                    $qualityEmbeddings
                    very aesthetic, masterpiece, best quality, ultra-detailed, miaoka, high contrast, huge filesize, perfect anatomy
                    (artist:wlop:1.0), (artist:moriimee:0.75), realistic, photorealistic
                """.trimIndent()

                val negative = """
                    $negativeEmbeddings
                    bad hands, missing fingers, bad feet, extra toes, lowres, (bad), text, error, fewer, extra, missing, worst quality, jpeg artifacts, low quality, watermark, unfinished, displeasing, oldest, early, signature, artistic error, username, scan, [abstract], english text, shiny hair
                """.trimIndent()

                ModelConfig(
                    clipSkip = null,
                    cfg = 0.5,
                    positiveOf = { assemble(profile, faceOverlay, body, handOverlay, scene, pose, lighting, framing, quality) },
                    negativeOf = { assemble(customNegative, negative) },
                    faceFixOf = { assemble(profile, faceOverlay, lighting, quality, faceImprove) },
                    handFixOf = { assemble(handOverlay, lighting, quality, handImprove) },
                )
            }

            Checkpoint.miaomiaoAnimeReality_ckn10 -> {
                val quality = """
                    $qualityEmbeddings
                    masterpiece, best quality, absurdres, newest, very aesthetic, (photo background:1.2), amazing quality, highres, ultra detailed, best anatomy, HDR, 8K, high detail RAW color art, high contrast, depth of field, blurry, high contrast, awesome, inspiring, cinematic composition, soft shadows, Film grain, shallow depth of field, highly detailed, high budget, cinemascope, epic, OverallDetail, color graded cinematic, atmospheric lighting, natural, shallow dof
                    (artist:wlop:0.9), (artist:moriimee:0.5), realistic
                """.trimIndent()

                val negative = """
                    $negativeEmbeddings
                    bad quality, bad hands, missing fingers, bad feet, extra toes, malformed hands, low quality, jpeg artifacts, old, oldest, signature, shiny_skin, lowres, (bad), limb asymmetry, text, error, fewer, extra, missing, worst quality, watermark, unfinished, displeasing, early, chromatic aberration, artistic error, username, scan, [abstract], english text
                """.trimIndent()

                ModelConfig(
                    clipSkip = -2,
                    cfg = 0.3,
                    positiveOf = { assemble(profile, faceOverlay, body, handOverlay, scene, pose, lighting, framing, quality) },
                    negativeOf = { assemble(customNegative, negative) },
                    faceFixOf = { assemble(profile, faceOverlay, lighting, quality, faceImprove) },
                    handFixOf = { assemble(handOverlay, lighting, quality, handImprove) },
                )
            }

            Checkpoint.oneObsession_v21Anime -> {
                val quality = """
                    $qualityEmbeddings
                    masterpiece, best quality, amazing quality, very awa, absurdres, newest, very aesthetic, depth of field, highres, perfect anatomy
                    flawless skin, smooth skin, porcelain skin, fair skin
                    (artist:wlop:0.7)
                    photorealistic, realistic
                """.trimIndent()

                val negative = """
                    $negativeEmbeddings
                    worst quality, normal quality, anatomical nonsense, bad anatomy, interlocked fingers, extra fingers, (watermark, signature, logo:1.4), transparent, low quality
                """.trimIndent()

                ModelConfig(
                    clipSkip = null,
                    cfg = 0.2,
                    positiveOf = { assemble(profile, faceOverlay, body, handOverlay, scene, pose, lighting, framing, quality) },
                    negativeOf = { assemble(customNegative, negative) },
                    faceFixOf = { assemble(profile, faceOverlay, lighting, quality, faceImprove) },
                    handFixOf = { assemble(handImprove, lighting, quality) },
                )
            }

            Checkpoint.oneobsession_01Noobai -> {
                val quality = """
                    $qualityEmbeddings
                    masterpiece, best quality, amazing quality, newest, very aesthetic, newest, highres, year 2026, high resolution, excellent
                    (artist:wlop:0.8), (artist:moriimee:0.5), realistic, photorealistic
                """.trimIndent()

                val negative = """
                    $negativeEmbeddings
                    worst quality, normal quality, quality, lowres, anatomical nonsense, bad anatomy, bad hands, mutated hands, interlocked fingers, extra fingers, Furry, low resolution, old, early, (logo, text, username, watermark, signature: 1.2)
                """.trimIndent()

                ModelConfig(
                    clipSkip = null,
                    cfg = 0.5,
                    positiveOf = { assemble(profile, faceOverlay, body, handOverlay, scene, pose, lighting, framing, quality) },
                    negativeOf = { assemble(customNegative, negative) },
                    faceFixOf = { assemble(profile, faceOverlay, lighting, quality, faceImprove) },
                    handFixOf = { assemble(handOverlay, lighting, quality, handImprove) },
                )
            }

            else -> TODO()
        }
    }