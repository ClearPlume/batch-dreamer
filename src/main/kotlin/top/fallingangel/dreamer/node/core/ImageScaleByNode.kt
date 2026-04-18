package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.UpscaleMethod
import top.fallingangel.dreamer.line.ImagePort
import top.fallingangel.dreamer.line.PortManager

class ImageScaleByNode(id: Int) : ComfyNode(id) {
    lateinit var image: ImagePort

    var method = UpscaleMethod.`nearest-exact`

    var scale = 1.0

    val imagePort = output(ImagePort(this, 0))

    override fun attach(manager: PortManager) {
        manager.bind(::image)
    }

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
                "image" to image.toConnection(),
                "upscale_method" to JsonPrimitive(method),
                "scale_by" to JsonPrimitive(scale),
            ),
            "ImageScaleBy",
            "Upscale Image By",
        )
    }
}

inline fun Workflow.imageScaleBy(block: ImageScaleByNode.() -> Unit): ImageScaleByNode {
    val scaleNode = ImageScaleByNode(nextId).apply(block)
    register(scaleNode)
    return scaleNode
}