package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.line.ClipPort
import top.fallingangel.dreamer.line.ConditioningPort
import top.fallingangel.dreamer.line.PortManager
import top.fallingangel.dreamer.line.ProducesConditioning

class TextEncodeNode(id: Int) : ComfyNode(id), ProducesConditioning {
    override val conditioningPort = ConditioningPort(this, 0)

    lateinit var clip: ClipPort

    lateinit var text: String

    override fun attach(manager: PortManager) {
        if (!::clip.isInitialized) {
            clip = manager.latest()
        }
    }

    override fun produce(manager: PortManager) {
        manager.add(conditioningPort)
    }

    override fun describe(): NodeDescriptor {
        return NodeDescriptor(
            mapOf(
                "text" to JsonPrimitive(text),
                "clip" to clip.toConnection(),
            ),
            "CLIPTextEncode",
            "CLIP Text Encode (Prompt)",
        )
    }
}

inline fun Workflow.textEncode(block: TextEncodeNode.() -> Unit): TextEncodeNode {
    val textEncode = TextEncodeNode(nextId).apply(block)
    register(textEncode)
    return textEncode
}

fun Workflow.textEncode(text: String): TextEncodeNode {
    return textEncode { this.text = text }
}