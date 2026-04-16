package top.fallingangel.dreamer.config

@Suppress("unused", "EnumEntryName")
enum class SamHintPattern {
    `center-1`, `horizontal-2`, `vertical-2`, `rect-4`, `diamond-4`,
    `mask-area`, `mask-points`, `mask-point-bbox`,
    none;

    companion object {
        val bboxPatterns = setOf(`center-1`, `horizontal-2`, `vertical-2`, `rect-4`, `diamond-4`, none)
        val maskPatterns = setOf(`mask-area`, `mask-points`, `mask-point-bbox`, none)
    }
}