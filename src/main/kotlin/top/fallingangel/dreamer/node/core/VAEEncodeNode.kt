package top.fallingangel.dreamer.node.core

import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.line.ImagePort
import top.fallingangel.dreamer.line.LatentPort
import top.fallingangel.dreamer.line.PortManager
import top.fallingangel.dreamer.line.VAEPort

class VAEEncodeNode(id: Int) : ComfyNode(id) {
    lateinit var pixels: ImagePort

    lateinit var vae: VAEPort

    val latentPort = output(LatentPort(this, 0))

    override fun attach(manager: PortManager) {
        manager.bind(::pixels)
        manager.bind(::vae)
    }

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
                "samples" to pixels.toConnection(),
                "vae" to vae.toConnection(),
            ),
            "VAEDecode",
            "VAE Decode",
        )
    }
}

inline fun Workflow.vaeEncode(block: VAEEncodeNode.() -> Unit): VAEEncodeNode {
    val vaeEncode = VAEEncodeNode(nextId).apply(block)
    register(vaeEncode)
    return vaeEncode
}

fun Workflow.vaeEncode(pixels: ImagePort): VAEEncodeNode {
    return vaeEncode {
        this.pixels = pixels
    }
}

fun Workflow.vaeEncode(): VAEEncodeNode {
    return vaeEncode { }
}