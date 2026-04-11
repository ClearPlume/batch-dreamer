package top.fallingangel.dreamer.line

interface ProducesModel {
    val modelPort: ModelPort
}

interface ProducesClip {
    val clipPort: ClipPort
}

interface ProducesVAE {
    val vaePort: VAEPort
}

interface ProducesLatent {
    val latentPort: LatentPort
}

interface ProducesImage {
    val imagePort: ImagePort
}

interface ProducesConditioning {
    val conditioningPort: ConditioningPort
}