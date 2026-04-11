package top.fallingangel.dreamer.node.core

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import top.fallingangel.dreamer.line.PortManager

abstract class ComfyNode(val id: Int) {
    /**
     * 将自身连接在特定端口上
     */
    open fun attach(manager: PortManager) {}

    /**
     * 创建端口
     */
    open fun produce(manager: PortManager) {}

    /**
     * 属性组装为ComfyApi的结构
     */
    fun toComfyApi(): JsonObject {
        val (params, classType, title) = describe()

        val paramMap = mapOf(
            "inputs" to JsonObject(params),
            "class_type" to JsonPrimitive(classType),
            "_meta" to JsonObject(mapOf("title" to JsonPrimitive(title))),
        )
        return JsonObject(paramMap)
    }

    /**
     * 收集节点信息
     */
    abstract fun describe(): NodeDescriptor
}

data class NodeDescriptor(
    val params: Map<String, JsonElement>,
    val classType: String,
    val title: String,
)