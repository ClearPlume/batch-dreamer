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

interface ProducesConditioning {
    val conditioningPort: ConditioningPort
}

interface ProducesLatent {
    val latentPort: LatentPort
}

interface ProducesImage {
    val imagePort: ImagePort
}

interface ProducesBBox {
    val bboxPort: BBoxPort
}

interface ProducesSegm {
    val segmPort: SegmPort
}

interface ProducesMask {
    val maskPort: MaskPort
}

interface ProducesSam {
    val samPort: SamPort
}

interface ProducesSchedulerFunc {
    val schedulerFuncPort: SchedulerFuncPort
}