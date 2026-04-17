package top.fallingangel.dreamer.line

import kotlin.reflect.KClass
import kotlin.reflect.KMutableProperty0

class PortManager {
    private val ports = mutableMapOf<KClass<out Port>, MutableList<Port>>()

    fun add(port: Port) {
        ports.getOrPut(port::class) { mutableListOf() }.add(port)
    }

    inline fun <reified T : Port> bind(property: KMutableProperty0<T>, optional: Boolean = false) {
        bind(T::class, property, optional)
    }

    @PublishedApi
    internal fun <T> bind(type: KClass<out Port>, property: KMutableProperty0<T>, optional: Boolean) {
        if (property.isInitialized()) {
            return
        }

        val list = ports[type] ?: run {
            if (optional) {
                return
            } else {
                error("No available <$type> port for '${property.name}'")
            }
        }
        if (list.size > 1) {
            error("Ambiguous <$type> port: ${list.size} available, use explicit reference")
        }
        @Suppress("UNCHECKED_CAST")
        property.set(list.last() as T)
    }

    private fun KMutableProperty0<*>.isInitialized(): Boolean {
        return try {
            get()
            true
        } catch (_: UninitializedPropertyAccessException) {
            false
        }
    }
}