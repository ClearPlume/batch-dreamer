package top.fallingangel.dreamer

import kotlinx.serialization.json.JsonPrimitive

fun <E : Enum<E>> JsonPrimitive(value: E): JsonPrimitive {
    return JsonPrimitive(value.name)
}