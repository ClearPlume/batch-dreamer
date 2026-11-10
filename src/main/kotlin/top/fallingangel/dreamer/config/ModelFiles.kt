package top.fallingangel.dreamer.config

/*
 * 各类模型文件的契约，由 :comfyModelRegistry 生成的同名枚举实现（如 UNet : UNetModel）
 * 新增模型类型时，在 build.gradle.kts 的 modelTypes 中登记并在此补上对应接口
 */

interface CheckpointModel {
    val value: String
}

interface UNetModel {
    val value: String
}

interface ClipModel {
    val value: String
}

interface EmbeddingModel {
    val value: String
}

interface VaeModel {
    val value: String
}

interface LoRAModel {
    val value: String
}

interface UpscalerModel {
    val value: String
}

interface BBoxModel {
    val value: String
}

interface SegmModel {
    val value: String
}

interface ControlNetModel {
    val value: String
}

interface SamModel {
    val value: String
}
