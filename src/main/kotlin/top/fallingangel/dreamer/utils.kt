package top.fallingangel.dreamer

import kotlinx.serialization.json.JsonPrimitive

fun <E : Enum<E>> JsonPrimitive(value: E): JsonPrimitive {
    return JsonPrimitive(value.name)
}

fun String.prompt(): String {
    return replace("^\\s*//.*|,$".toRegex(RegexOption.MULTILINE), "").replace("(\r?\n){2,}".toRegex(), "\n").trim()
}
