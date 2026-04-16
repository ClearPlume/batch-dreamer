package top.fallingangel.dreamer.node.core

import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.line.*

class VAEDecodeNode(id: Int) : ComfyNode(id), ProducesImage {
    override val imagePort = ImagePort(this, 0)

    lateinit var samples: LatentPort

    lateinit var vae: VAEPort

    override fun attach(manager: PortManager) {
        if (!::samples.isInitialized) {
            samples = manager.latest()
        }
        if (!::vae.isInitialized) {
            vae = manager.latest()
        }
    }

    override fun produce(manager: PortManager) {
        manager.add(imagePort)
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