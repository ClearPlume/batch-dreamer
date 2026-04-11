package top.fallingangel.dreamer.line

import kotlin.reflect.KClass

class PortManager {
    private val ports = mutableMapOf<KClass<out Port>, MutableList<Port>>()

    inline fun <reified T : Port> add(port: T) {
        add(T::class, port)
    }

    @PublishedApi
    internal fun add(type: KClass<out Port>, port: Port) {
        require(type.isInstance(port)) {
            "Port type mismatch: expected <${type.simpleName}>, got <${port::class.simpleName}>"
        }

        ports.getOrPut(type) { mutableListOf() }.add(port)
    }

    inline fun <reified T : Port> latest(): T {
        return latest(T::class)
    }

    @PublishedApi
    internal fun <T> latest(type: KClass<out Port>): T {
        val list = ports[type] ?: error("No available <$type> port")
        if (list.size > 1) {
            error("Ambiguous <$type> port: ${list.size} available, use explicit reference")
        }
        @Suppress("UNCHECKED_CAST")
        return list.last() as T
    }
}