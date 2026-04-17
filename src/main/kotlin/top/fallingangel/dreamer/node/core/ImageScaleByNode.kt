package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.UpscaleMethod
import top.fallingangel.dreamer.line.ImagePort
import top.fallingangel.dreamer.line.PortManager
import top.fallingangel.dreamer.line.ProducesImage

class ImageScaleByNode(id: Int) : ComfyNode(id), ProducesImage {
    override val imagePort = ImagePort(this, 0)

    lateinit var image: ImagePort

    var method = UpscaleMethod.`nearest-exact`

    var scale = 1.0

    override fun attach(manager: PortManager) {
        manager.bind(::image)
    }

    override fun produce(manager: PortManager) {
        manager.add(imagePort)
    }

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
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