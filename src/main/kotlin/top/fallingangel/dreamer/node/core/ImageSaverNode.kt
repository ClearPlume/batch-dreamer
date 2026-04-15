package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.config.Extension
import top.fallingangel.dreamer.line.ImagePort
import top.fallingangel.dreamer.line.PortManager

class ImageSaverNode(id: Int) : ComfyNode(id) {
    lateinit var images: ImagePort

    lateinit var name: String

    lateinit var extension: Extension

    lateinit var path: String

    override fun attach(manager: PortManager) {
        if (!::images.isInitialized) {
            images = manager.latest()
        }
    }

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
                "filename" to JsonPrimitive(name),
                "extension" to JsonPrimitive(extension),
                "path" to JsonPrimitive(path),
                "lossless_webp" to JsonPrimitive(true),
                "quality_jpeg_or_webp" to JsonPrimitive(100),
                "optimize_png" to JsonPrimitive(false),
                "embed_workflow" to JsonPrimitive(false),
                "save_workflow_as_json" to JsonPrimitive(false),
                "counter" to JsonPrimitive(1),
                "time_format" to JsonPrimitive("%Y-%m-%d-%H%M%S"),
                "show_preview" to JsonPrimitive(false),
                "images" to images.toConnection()
            ),
            "Image Saver Simple",
            "Image Saver Simple",
        )
    }
}

inline fun Workflow.imageSaver(block: ImageSaverNode.() -> Unit): ImageSaverNode {
    val saver = ImageSaverNode(nextId).apply(block)
    register(saver)
    return saver
}