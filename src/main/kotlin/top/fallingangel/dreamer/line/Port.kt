package top.fallingangel.dreamer.line

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import top.fallingangel.dreamer.node.core.ComfyNode

sealed class Port(val node: ComfyNode, val slotIndex: Int) {
    fun toConnection(): JsonArray {
        return buildJsonArray {
            add(node.id.toString())
            add(slotIndex)
        }
    }
}

class ModelPort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex)
class ClipPort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex)
class VAEPort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex)
class ConditioningPort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex)
class LatentPort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex)
class ImagePort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex)
class BBoxPort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex)
class SegmPort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex)
class MaskPort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex)
class SamPort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex)
class SchedulerFuncPort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex)
class UpscalerPort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex)
class SigmasPort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex)
class SamplerPort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex)
class IntPort(node: ComfyNode, slotIndex: Int) : Port(node, slotIndex), IntInput {
    override fun toJson() = toConnection()
}