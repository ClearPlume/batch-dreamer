package top.fallingangel.dreamer.workflow

data class Shot(
    // 完整基底：角色名 + 系列 + 头部特征
    val profile: String,

    // 面部叠加效果：汗、液体、妆容、涂写等场景施加的临时状态
    val faceOverlay: String,

    // 身体区域：服装、配饰、身体暴露、身体区域效果、外部物体
    val body: String,

    // 在哪、周围有什么、时间氛围
    val scene: String,

    // 纯动作，不带修饰
    val pose: String,

    // 独立，两阶段共享
    val lighting: String = "",

    // 视角 + 取景范围 + 构图手法
    val framing: String = "",

    // 可选负面
    val customNegative: String = "",

    // 面部增强，仅脸部修复阶段，常量
    val faceImprove: String = "detailed face, beautiful eyes",

    // 手部增强，仅手修复阶段，常量
    val handImprove: String = "perfect hands, delicate fingers",

    // 质量控制，常量
    val quality: String = """
        embedding:Stable_Yogis_General_Positives_V1
        embedding:Stable_Yogis_Anatomy_Positives_V1
        embedding:Stable_Yogis_Realism_Positives_V1
        embedding:lazypos, embedding:lazyreal, realistic, photorealistic, subsurface scattering, sharp focus, depth of field
    """.trimIndent(),
) {
    val positive: String
        get() {
            val prompt = listOf(quality, profile, faceOverlay, body, scene, pose, lighting, framing)
            return prompt.filter(String::isNotBlank).joinToString("\n\n") { it.replace(Regex("//.+"), "") }
        }

    val negative: String
        get() {
            val base = """
                embedding:Stable_Yogis_General_Negatives_V1-neg
                embedding:Stable_Yogis_Anatomy_Negatives_V1-neg
                embedding:Stable_Yogis_Realism_Negatives_V1-neg
                embedding:lazyneg, embedding:lazyhand, embedding:lazywet
            """.trimIndent()
            return base + "\n\n" + customNegative
        }

    val faceFix: String
        get() {
            val prompt = listOf(quality, faceImprove, profile, faceOverlay, lighting)
            return prompt.filter(String::isNotBlank).joinToString("\n\n") { it.replace(Regex("//.+"), "") }
        }

    val handFix: String
        get() {
            val prompt = listOf(quality, handImprove, lighting)
            return prompt.filter(String::isNotBlank).joinToString("\n\n") { it.replace(Regex("//.+"), "") }
        }
}