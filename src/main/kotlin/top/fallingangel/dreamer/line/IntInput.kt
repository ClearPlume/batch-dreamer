package top.fallingangel.dreamer.line

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

/**
 * INT 类型的输入：字面量或上游节点的 INT 端口
 */
sealed interface IntInput {
    fun toJson(): JsonElement
}

@JvmInline
value class IntLiteral(val value: Int) : IntInput {
    override fun toJson(): JsonElement {
        return JsonPrimitive(value)
    }
}

fun int(value: Int): IntInput {
    return IntLiteral(value)
}
