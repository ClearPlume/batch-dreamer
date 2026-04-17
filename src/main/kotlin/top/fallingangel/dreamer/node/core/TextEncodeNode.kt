package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.Workflow
import top.fallingangel.dreamer.line.ClipPort
import top.fallingangel.dreamer.line.ConditioningPort
import top.fallingangel.dreamer.line.PortManager

class TextEncodeNode(id: Int) : ComfyNode(id) {
    lateinit var clip: ClipPort

    lateinit var text: String

    val conditioningPort = output(ConditioningPort(this, 0))

    override fun attach(manager: PortManager) {
        manager.bind(::clip)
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