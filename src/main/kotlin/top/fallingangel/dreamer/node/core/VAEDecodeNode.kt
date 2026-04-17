package top.fallingangel.dreamer.node.core

import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.line.ImagePort
import top.fallingangel.dreamer.line.LatentPort
import top.fallingangel.dreamer.line.PortManager
import top.fallingangel.dreamer.line.VAEPort

class VAEDecodeNode(id: Int) : ComfyNode(id) {
    lateinit var samples: LatentPort

    lateinit var vae: VAEPort

    val imagePort = output(ImagePort(this, 0))

    override fun attach(manager: PortManager) {
        manager.bind(::samples)
        manager.bind(::vae)
    }

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
                "samples" to samples.toConnection(),
                "vae" to vae.toConnection(),
            ),
            "VAEDecode",
            "VAE Decode",
        )
    }
}

inline fun Workflow.vaeDecode(block: VAEDecodeNode.() -> Unit): VAEDecodeNode {
    val vaeDecode = VAEDecodeNode(nextId).apply(block)
    register(vaeDecode)
    return vaeDecode
}

fun Workflow.vaeDecode(samples: LatentPort): VAEDecodeNode {
    return vaeDecode {
        this.samples = samples
    }
}