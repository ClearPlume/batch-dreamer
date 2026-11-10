package top.fallingangel.dreamer.node.core

import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.UpscalerModel
import top.fallingangel.dreamer.line.ImagePort
import top.fallingangel.dreamer.line.PortManager
import top.fallingangel.dreamer.line.UpscalerPort

class ImageScaleByModelNode(id: Int) : ComfyNode(id) {
    lateinit var upscaler: UpscalerPort

    lateinit var image: ImagePort

    val imagePort = output(ImagePort(this, 0))

    override fun attach(manager: PortManager) {
        manager.bind(::image)
    }

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
                "upscale_model" to upscaler.toConnection(),
                "image" to image.toConnection(),
            ),
            "ImageUpscaleWithModel",
            "Upscale Image (using Model)",
        )
    }
}

inline fun Workflow.imageScaleByModel(block: ImageScaleByModelNode.() -> Unit): ImageScaleByModelNode {
    val scaleByModelNode = ImageScaleByModelNode(nextId).apply(block)
    register(scaleByModelNode)
    return scaleByModelNode
}

fun Workflow.imageScaleByModel(model: UpscalerModel): ImageScaleByModelNode {
    val upscaler = upscaler(model)

    return imageScaleByModel {
        this.upscaler = upscaler.upscalerPort
    }
}

fun Workflow.imageScaleByModel(model: UpscalerModel, image: ImagePort): ImageScaleByModelNode {
    val upscaler = upscaler(model)

    return imageScaleByModel {
        this.upscaler = upscaler.upscalerPort
        this.image = image
    }
}