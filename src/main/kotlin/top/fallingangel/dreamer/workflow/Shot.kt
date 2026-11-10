package top.fallingangel.dreamer.workflow

data class Shot(
    // 完整基底：角色名 + 系列 + 头部特征
    val profile: String,

    // 面部叠加效果：汗、液体、妆容、涂写等场景施加的临时状态
    val faceOverlay: String = "",

    // 身体区域：服装、配饰、身体暴露、身体区域效果、外部物体
    val body: String = "",

    // 手部叠加效果：汗、液体、涂写等场景施加的临时状态
    val handOverlay: String = "",

    // 在哪、周围有什么、时间氛围
    val scene: String = "",

    // 纯动作，不带修饰
    val pose: String = "",

    // 光影，所有阶段共享
    val lighting: String = "",

    // 视角 + 取景范围 + 构图手法
    val framing: String = "",

    // 可选负面
    val customNegative: String = "",

    // 正面自然语言
    val nlPositive: String = "",

    // 负面自然语言
    val nlNegative: String = "",
) {
    val skinImprove = "flawless skin, smooth skin, fair skin"

    val faceImprove = "detailed hair, detailed face, perfect face, beautiful eyes"

    val handImprove = "perfect hands, delicate fingers, perfect fingers"
}