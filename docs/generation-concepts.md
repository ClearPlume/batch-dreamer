# 生成预设与方案：概念设计

状态：架构、预设、方案、计划的概念边界已确认；预设到方案的 DSL 方向已通过最小实验；架构如何 resolve 方案并生成计划仍待实验，留到下一轮实验继续。

## 四个概念

| 概念 | 职责 |
| --- | --- |
| 架构 | Anima、MOSS、SDXL 等不同的工作流，决定如何解释参数、连接节点以及生成计划。 |
| 预设 | 提前定好的参数组合，用于复用和省事。只声明这个预设明确指定的参数，不是节点图。 |
| 方案 | 一次生成所需的全部参数集合。通常由预设经过本次 DSL 调整得到，仍然是参数，不绑定具体架构。 |
| 计划 | 架构应用方案后的产物，包含具体工作流以及执行、打印等动作。 |

```text
预设 ── DSL 调整 ──→ 方案 ──架构 resolve──→ 计划
```

架构不绑定进预设。架构与预设分别选择。

## 已确认的 DSL 方向

预设本身就是一组参数对象，DSL 只是提供本次修改入口。普通字段直接赋值，嵌套配置使用同名 block：

```kotlin
inline fun Preset.sampling(block: Sampling.() -> Unit) = sampling.apply(block)
inline fun Preset.regionDetailer(block: RegionDetailer.() -> Unit) = regionDetailer.apply(block)
inline fun generation(preset: Preset, block: Preset.() -> Unit) = preset.apply(block)

val scheme = generation(MOSSPreset()) {
    model = UNet.`OneObsession_MOSS_BASE_v1-INT8`
    sampling { sampler = Sampler.euler }
    regionDetailer { bbox = BBox.hand_yolov9c }
}
```

`scheme` 就是方案。快捷方法可以封装一组相关参数，但不引入新的配置层。

当前实验已经验证了预设值和 DSL 覆盖的行为。预设中的值可以被 DSL 局部覆盖，未覆盖的值继续保留预设值。例如预设中的主采样器可以被 `sampling { sampler = ... }` 覆盖，RegionDetailer 也可以单独覆盖自己的字段。

## 参数回退与架构解释

配置层只有两级参数来源：本次 DSL 直接赋值和预设中的值。未修改的字段保留预设值；显式赋值覆盖预设值。可空字段表达“没有提供”，最终如何处理由架构 resolve 和节点决定。

预设不因为方便实现而复制参数。比如预设没有明确要求 RegionDetailer 使用什么 sampler，就让 RegionDetailer 的 sampler 保持为空。架构在 resolve 时可以把方案参数用于多个节点；例如 RegionDetailer 未单独指定 sampler 时，可以使用工作流采样参数。这属于架构解释，不是额外的工作流默认层。

方案是跨架构的抽象参数集合。不同架构都可以消费权重、CLIP、VAE、提示词、尺寸、采样和 seed 等生成参数。提示词还应表达前缀、风格、正文、负面和后缀等语义，普通生成和局部重绘各自可以拥有一份这样的提示词结构。架构负责把这些语义解释成自己的节点和提示词流程。

## 实验场景的范围

此前实验使用了 `Preset`、`Sampling`、`RegionDetailer` 三个对象，以及模型资源、采样参数、超分和 bbox 等字段。这是验证 Scheme 可配置性的最小合集，不是已经确定的完整配置结构。当前实验没有覆盖完整方案所需的提示词、尺寸、seed、输出等字段。

超分和 bbox 在配置层可以表现为资源参数，架构如何消费它们仍未确定。RegionDetailer 是否以及如何使用这些参数，也属于 resolve 的职责。

## 校验边界与明确不做

配置层不重复检查节点字段；节点负责局部自检。明确不做持久化、执行快照、配方版本管理、配置审计、节点规则副本、覆盖状态机或额外的工作流默认层。

## 下一轮：架构 resolve 与计划

DSL 方向暂告完成。下一轮实验放在 `src/test/kotlin/top/fallingangel/dreamer/experimental/generationdsl/`，不直接实施整个重构。可以先实验一个表示架构的 sealed 接口，当前已知行为是 `resolve`。待验证的是架构如何将同一方案映射到不同节点结构，以及计划如何保存具体工作流和生成、打印等动作。

实验应覆盖 MOSS、Anima 和 SDXL，用来验证更换架构或模型时调用侧是否无需大幅修改。seed 本身属于方案参数，resolve 读取并写入具体工作流即可，不另设独立的“固定 seed”阶段。这些是 resolve 和计划 API 的待验证项，不再重新实验方案 DSL。
