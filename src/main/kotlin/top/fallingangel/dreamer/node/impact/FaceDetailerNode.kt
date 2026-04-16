package top.fallingangel.dreamer.node.impact

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.GuideSizeBasis
import top.fallingangel.dreamer.config.SamHintPattern
import top.fallingangel.dreamer.config.Sampler
import top.fallingangel.dreamer.config.Scheduler
import top.fallingangel.dreamer.line.*
import top.fallingangel.dreamer.node.core.ComfyNode
import top.fallingangel.dreamer.node.core.NodeDescriptor
import kotlin.properties.Delegates

@DslMarker
annotation class FaceDetailerDsl

@FaceDetailerDsl
class FaceDetailerNode(id: Int) : ComfyNode(id), ProducesImage, ProducesMask {
    @FaceDetailerDsl
    class BBoxConfig {
        var threshold = 0.5
        var dilation = 10
        var cropFactor = 3.0
    }

    @FaceDetailerDsl
    class SamConfig {
        var hintPattern = SamHintPattern.`center-1`
        var dilation = 0
        var threshold = 0.93
        var bboxExpansion = 0
        var maskHintThreshold = 0.7
        var maskHintUseNegative = false
    }

    override val imagePort = ImagePort(this, 0)

    val croppedRefinedPort = ImagePort(this, 1)

    val croppedEnhancedAlphaPort = ImagePort(this, 2)

    override val maskPort = MaskPort(this, 3)

    val cnetImagesPort = ImagePort(this, 5)

    lateinit var image: ImagePort

    lateinit var model: ModelPort

    lateinit var clip: ClipPort

    lateinit var vae: VAEPort

    lateinit var positive: ConditioningPort

    lateinit var negative: ConditioningPort

    lateinit var bbox: BBoxPort

    lateinit var sam: SamPort

    lateinit var segm: SegmPort

    lateinit var schedulerFunc: SchedulerFuncPort

    var guideSize = 512

    var guideSizeBasis = GuideSizeBasis.bbox

    var maxSize = 1024

    var seed by Delegates.notNull<ULong>()

    var steps = 20

    var cfg = 8.0

    lateinit var sampler: Sampler

    lateinit var scheduler: Scheduler

    var denoise = 0.5

    var feather = 5

    var addNoiseMask = true

    var alwaysInpaint = true

    private var _bboxConfig = BBoxConfig()
    private var bboxConfigCalled = false

    private lateinit var _samConfig: SamConfig

    var dropSize = 10

    var wildcard = ""

    var cycle = 1

    var useInpaintMode = false

    var noiseMaskFeather = 20

    var useTiledEncode = false

    var useTiledDecode = false

    fun bboxConfig(block: BBoxConfig.() -> Unit) {
        check(!bboxConfigCalled) { "`bboxConfig {}` can only be called once" }
        _bboxConfig = BBoxConfig().apply(block)
        bboxConfigCalled = true
    }

    fun samConfig(block: SamConfig.() -> Unit) {
        if (::_samConfig.isInitialized) {
            error("samConfig already set")
        } else {
            _samConfig = SamConfig().apply(block)
        }
    }

    override fun attach(manager: PortManager) {
        with(manager) {
            bind(::image)
            bind(::model)
            bind(::clip)
            bind(::vae)
            bind(::bbox)
            bind(::sam, true)
            bind(::segm, true)
            bind(::schedulerFunc, true)
        }
    }

    override fun produce(manager: PortManager) {
        manager.add(imagePort)
        manager.add(croppedRefinedPort)
        manager.add(croppedEnhancedAlphaPort)
        manager.add(maskPort)
        manager.add(cnetImagesPort)
    }

    @OptIn(ExperimentalSerializationApi::class)
    override fun describe(): NodeDescriptor {
        require(guideSize in 64..16384) { "guideSize must between 64 and 16384, got <$guideSize>" }
        require(guideSize % 8 == 0) { "guideSize must be divisible by 8, got <$guideSize>" }
        require(maxSize in 64..16384) { "maxSize must between 64 and 16384, got <$maxSize>" }
        require(maxSize % 8 == 0) { "maxSize must be divisible by 8, got <$maxSize>" }
        require(steps in 1..10000) { "steps must between 1 and 10000, got <$steps>" }
        require(cfg in 0.0..100.0) { "cfg must between 0.0 and 100.0, got <$cfg>" }
        require(denoise in 0.0..1.0) { "denoise must between 0.0 and 1.0, got <$denoise>" }
        require(feather in 0..100) { "feather must between 0 and 100, got <$feather>" }
        require(_bboxConfig.threshold in 0.0..1.0) { "bboxThreshold must between 0 and 1.0, got <${_bboxConfig.threshold}>" }
        require(_bboxConfig.dilation in -512..512) { "bboxDilation must between -512 and 512, got <${_bboxConfig.dilation}>" }
        require(_bboxConfig.cropFactor in 1.0..10.0) { "bboxCropFactor must between 1 and 10, got <${_bboxConfig.cropFactor}>" }

        if (::_samConfig.isInitialized) {
            if (::segm.isInitialized) {
                require(_samConfig.hintPattern in SamHintPattern.maskPatterns) {
                    "segm detector provides mask, should use mask-based hintPattern, got <${_samConfig.hintPattern}>"
                }
            } else {
                require(_samConfig.hintPattern in SamHintPattern.bboxPatterns) {
                    "no segm detector configured, but got mask-based hintPattern <${_samConfig.hintPattern}>. " +
                            "Either configure a segm detector or use a geometric hintPattern"
                }
            }

            require(_samConfig.dilation in -512..512) { "samDilation must between -512 and 512, got <${_samConfig.dilation}>" }
            require(_samConfig.threshold in 0.0..1.0) { "samThreshold must between 0 and 1.0, got <${_samConfig.threshold}>" }
            require(_samConfig.bboxExpansion in 0..1000) { "samBBoxExpansion must between 0 and 1000, got <${_samConfig.bboxExpansion}>" }
            require(_samConfig.maskHintThreshold in 0.0..1.0) { "samMaskHintThreshold must between 0 and 1.0, got <${_samConfig.maskHintThreshold}>" }
        }

        require(dropSize in 1..16384) { "dropSize must between 1 and 16384, got <$dropSize>" }
        require(cycle in 1..10) { "cycle must between 1 and 10, got <$cycle>" }
        require(noiseMaskFeather in 0..100) { "noiseMaskFeather must between 0 and 100, got <$noiseMaskFeather>" }

        return NodeDescriptor(
            buildMap {
                put("image", image.toConnection())
                put("model", model.toConnection())
                put("clip", clip.toConnection())
                put("vae", vae.toConnection())
                put("positive", positive.toConnection())
                put("negative", negative.toConnection())
                put("bbox_detector", bbox.toConnection())

                if (::sam.isInitialized) {
                    put("sam_model_opt", sam.toConnection())
                }

                if (::segm.isInitialized) {
                    put("segm_detector_opt", segm.toConnection())
                }

                if (::schedulerFunc.isInitialized) {
                    put("scheduler_func_opt", schedulerFunc.toConnection())
                }

                put("guide_size", JsonPrimitive(guideSize))
                put("guide_size_for", JsonPrimitive(guideSizeBasis == GuideSizeBasis.bbox))
                put("max_size", JsonPrimitive(maxSize))
                put("seed", JsonPrimitive(seed))
                put("steps", JsonPrimitive(steps))
                put("cfg", JsonPrimitive(cfg))
                put("sampler_name", JsonPrimitive(sampler))
                put("scheduler", JsonPrimitive(scheduler))
                put("denoise", JsonPrimitive(denoise))
                put("feather", JsonPrimitive(feather))
                put("noise_mask", JsonPrimitive(addNoiseMask))
                put("force_inpaint", JsonPrimitive(alwaysInpaint))
                put("bbox_threshold", JsonPrimitive(_bboxConfig.threshold))
                put("bbox_dilation", JsonPrimitive(_bboxConfig.dilation))
                put("bbox_crop_factor", JsonPrimitive(_bboxConfig.cropFactor))
                put("sam_detection_hint", JsonPrimitive(_samConfig.hintPattern))
                put("sam_dilation", JsonPrimitive(_samConfig.dilation))
                put("sam_threshold", JsonPrimitive(_samConfig.threshold))
                put("sam_bbox_expansion", JsonPrimitive(_samConfig.bboxExpansion))
                put("sam_mask_hint_threshold", JsonPrimitive(_samConfig.maskHintThreshold))
                put("sam_mask_hint_use_negative", JsonPrimitive(_samConfig.maskHintUseNegative))
                put("drop_size", JsonPrimitive(dropSize))
                put("wildcard", JsonPrimitive(wildcard))
                put("cycle", JsonPrimitive(cycle))
                put("inpaint_model", JsonPrimitive(useInpaintMode))
                put("noise_mask_feather", JsonPrimitive(noiseMaskFeather))
                put("tiled_encode", JsonPrimitive(useTiledEncode))
                put("tiled_decode", JsonPrimitive(useTiledDecode))
            },
            "FaceDetailer",
            "FaceDetailer",
        )
    }
}

inline fun Workflow.faceDetailer(block: FaceDetailerNode.() -> Unit): FaceDetailerNode {
    val faceDetailerNode = FaceDetailerNode(nextId).apply(block)
    register(faceDetailerNode)
    return faceDetailerNode
}