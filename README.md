# batch-dreamer

A Kotlin DSL tool for batch-building and submitting ComfyUI workflows.

## What It Does

Author ComfyUI workflows as type-safe Kotlin code, then run them in batch
against a local ComfyUI instance.

The DSL is a **refactor** of ComfyUI's node graph, not a 1:1 translation —
nodes are typed classes, connections are typed ports, invalid graphs fail
at compile time or during `describe()`. GUI-era baggage (pipe nodes,
reroute helpers, ambiguous enum-as-boolean parameters) is re-evaluated
rather than mirrored. See 备忘 for the guiding principles.

Typical workflow: describe one or more shots (prompt + config), pick a
mode (`Test(n)` / `Production(n)`), let the runner submit `shots × n`
jobs — no manual copy-paste between generations.

> **Status:** mid-refactor. The typed node system under `node/` is progressively replacing the legacy template-based `WorkflowBuilder`.
> Design principles in 备忘 are tentative until enough nodes are ported to validate them.

## Design

The core idea is to express **node relationships** through a DSL. Each node is a typed class with an abstract base (`ComfyNode`) representing
shared behavior. Nodes declare their outputs as typed ports (`ModelPort`, `ClipPort`, `VAEPort`, etc.), which other nodes reference as inputs —
forming an explicit, type-safe dependency graph.

```kotlin
workflow {
    checkpoint(Model.MiaoMiaoHAREM)
    val cuttedClip = clipLastLayer(-2)

    val positive = textEncode {
        clip = cuttedClip.clipPort
        text = ayaka.positive
    }
    val negative = textEncode {
        clip = cuttedClip.clipPort
        text = ayaka.negative
    }

    emptyLatent {
        width = 1024
        height = 1536
    }

    val sampler = sampler {
        this.positive = positive.conditioningPort
        this.negative = negative.conditioningPort
        seed = Random.nextULong()
        steps = 30
        cfg = 5.0
        sampler = Sampler.EulerAncestral
        scheduler = Scheduler.Karras
        denoise = 1.0
    }

    vaeDecode {
        samples = sampler.latentPort
    }

    imageSaver {
        name = "神里绫华"
        path = "C:\\Users\\15203\\ComfyUI\\output"
        extension = Extension.PNG
    }
}
```

> Note: `positive` / `negative` 需要显式引用因为 Conditioning 在池里会有多实例；`model` / `clip` / `vae` 未在 sampler 块中出现，因为端口池自动解析（池中仅一个实例时无歧义）。

## Architecture

```
Generator.kt              Entry point — define shots, configure workflow, submit
  generate(mode) { }      Batch control (repeat count, test vs production)
    workflow { }          DSL — wire nodes, configure parameters
      ComfyNode           Abstract base for all nodes
      PortManager         Tracks produced ports, resolves node connections
      http.sendPrompt()   Submits built JSON to ComfyUI (localhost:8188)
```

## Node Packages

Nodes live under `node/`, organized by the ComfyUI extension they belong to:

| Package       | Source                                                                 |
|---------------|------------------------------------------------------------------------|
| `node/core`   | ComfyUI built-in nodes                                                 |
| `node/impact` | comfyui-impact-pack + comfyui-impact-subpack (merged into one package) |
| `node/<ext>`  | Other extensions, one package each                                     |

## Key Concepts

### `Shot` — Prompt Structure

> The current `Shot` structure is carried over from the pre-refactor codebase and will be redesigned once the first end-to-end typed-node workflow is validated.
> Fields and assembly rules below reflect current behavior, not the target design.

A `Shot` represents one image task, broken into semantic layers:

| Field         | Role                                       |
|---------------|--------------------------------------------|
| `profile`     | Character name, series, base features      |
| `body`        | Clothing, accessories, exposed areas       |
| `scene`       | Location, environment, time of day         |
| `pose`        | Actions and posture                        |
| `faceOverlay` | Temporary face states (blush, sweat, etc.) |
| `framing`     | Camera angle and composition               |
| `lighting`    | Lighting description                       |
| `negative`    | Optional negative prompt additions         |

These are assembled into a `positive` prompt and a `faceFix` prompt automatically.

### `GenerateMode`

| Mode            | Behavior                              |
|-----------------|---------------------------------------|
| `Test(n)`       | n repeat, uses low-res preview output |
| `Production(n)` | n repeats, full resolution            |

## Requirements

- ComfyUI running locally on port `8188`
- Required ComfyUI extensions: Impact Pack / Impact Subpack / ...
- JDK 21

## Running

```bash
./gradlew run                    # Submit configured shots
./gradlew run --args="state"     # Check queue state
./gradlew run --args="clear"     # Clear queue and interrupt current job
```

## 备忘

### 设计原则

**0. DSL 是对 ComfyUI 的 refactor，不是翻译。凡是 ComfyUI 的 GUI 包袱，在 DSL 层都值得重新评估。**
1. 字面量保真，Kotlin 不合法时用反引号
2. 参数名去除 ComfyUI 前缀后 snake→camel 机械翻译
3. 节点类型名采用家族规范（xxxDetector / xxxDetailer / xxxSampler）
4. 类型错误才改类型，命名误导才改名，其他保持 1:1
5. 校验在 `describe()` 里做，前移 ComfyUI 运行时错误

### 节点映射模式

ComfyUI 节点到 DSL 节点不是 1:1 映射。某些 ComfyUI 节点的设计逻辑根植于图形界面（视觉接线、动态分派、多输出复用），到了类型安全的代码 DSL 层，需要重新评估其映射方式。

本章节列出已识别的映射模式：

1. **互斥输出拆分** —— 一个 ComfyUI 节点对应多个 DSL 类（输入参数动态决定输出路径的场景）
2. **主副产出分离** —— 一个 DSL 类内部区分主产出（进池）与副产出（变量引用）
3. **GUI 工具节点的省略** —— 不实现纯接线用途的 ComfyUI 节点

每种模式独立成节，列出触发场景、策略、原理、代价、识别信号。遇到新节点时按这三条对照排查，命中即套用。

#### 互斥输出拆分

**触发场景：** ComfyUI 原生节点存在"一个节点类型，多个输出槽，根据输入参数动态决定哪个槽有效"的设计。

**典型案例：** `UltralyticsDetectorProvider` —— 单节点类型，输出槽 0 是 BBOX_DETECTOR，输出槽 1 是 SEGM_DETECTOR。节点根据 model_name（`bbox/*.pt` 或
`segm/*.pt`）决定路由到哪个槽，另一个槽在运行时无效。

**DSL 层策略：** 拆成 N 个 Kotlin 节点类，每类对应一条输出路径。各自持有独立的 Produces 接口、独立的端口声明、独立的参数枚举（若参数也互斥）。所有类的
`describe()` 输出相同的 `class_type`，对 ComfyUI 表现为同一个节点。

**为什么拆：**

- 端口池模型要求端口是**静态声明**的产出承诺，不是运行时条件产物。强行把"可能产出 A 或 B"塞进一个类，会让 Produces 接口失去类型保证，端口池出现幽灵端口。
- 输入参数（如模型文件名）与输出类型存在函数关系时，用不同的 DSL 入口承担这个分派，比在一个入口内做运行时分派更符合 Kotlin 的类型系统。
- 互斥参数放进同一个枚举会让用户能写出编译通过但语义错误的代码（用 segm 模型调出 bbox 端口）。拆分后编译期即锁死。

**代价与接受：** 一个 ComfyUI 节点类型对应多个 DSL 类，概念上有轻微泄漏。接受这个代价，因为 ComfyUI 原节点本身就是"多个功能硬塞在一个节点里"的设计，DSL
拆回去更贴近它的本质结构。

**识别触发条件的信号：**

1. 节点有多个输出槽，但文档/行为表明同一次运行只有部分槽有效
2. 输入参数决定哪些输出槽有效（通常是文件名后缀、模式枚举、bool 开关）
3. 下游节点对不同输出槽的消费方式完全不同（不同的端口类型）

命中任意两条，考虑拆分。三条都命中，必拆。

#### 多同类型输出的主副产出分离

**触发场景：** ComfyUI 原生节点在同一次运行中产出多个相同端口类型的输出，其中只有一个在主干工作流里被常规消费，其余是诊断/中间产物/特殊用途。

**典型案例：** `FaceDetailer` —— 产出 4 个 Image 类型的输出：

- 输出槽 0：`image`（最终修复图）—— 主干产出，流向 VAEEncode/SaveImage/下一个 KSampler
- 输出槽 1：`cropped_refined`（裁切修复图数组）—— 诊断/调试用
- 输出槽 2：`cropped_enhanced_alpha`（带 alpha 的裁切图数组）—— 特殊合成用途
- 输出槽 5：`cnet_images`（ControlNet 预处理图数组）—— 诊断用

**DSL 层策略：** 节点类持有所有端口作为属性字段，但**只有主产出通过 Produces 接口暴露**，因此只有主产出进入端口池。副产出作为节点实例的公开属性存在，需要的消费者显式引用。

```kotlin
class FaceDetailer(id: Int) : ComfyNode(id), ProducesImage, ProducesMask, ProducesDetailerPipe {
    override val imagePort = ImagePort(this, 0)  // 主产出：通过接口暴露，进池

    // 副产出：节点属性，不进池，需要时显式引用
    val croppedRefinedPort = ImagePort(this, 1)
    val croppedEnhancedAlphaPort = ImagePort(this, 2)
    val cnetImagesPort = ImagePort(this, 5)

    override val maskPort = MaskPort(this, 3)
    override val detailerPipePort = DetailerPipePort(this, 4)
}
```

**调用侧：**

```kotlin
val detailer = faceDetailer { 
    // ...
}
// 后续节点自动 attach detailer.imagePort（池里唯一的 Image 主产出）

// 需要诊断图时显式引用副产出
saveImage { image = detailer.croppedRefinedPort }
```

**为什么分离：**

- 如果所有同类型端口都进池，池里瞬间出现多个 Image，触发"多实例歧义"规则，每次后续 Image 消费都要显式引用。但 99% 的场景下用户只想用主产出，这是不必要的摩擦。
- 副产出的扇入扇出极低——消费它们的节点屈指可数，消费者明确知道自己要哪个。符合"端口池管管线主干，不管配件和副产出"的第二层分层规则。
- Produces 接口的"每种类型一个端口"契约得以保留，不需要引入 `List<Port>` 等复杂形状。

**主产出的判定：**

主产出是**语义判断**，不是机械规则（不是"第一个槽"，不是"文档第一个提到的"）。作者基于对节点典型用法的理解决定哪个端口最常被主干消费。

判定依据：

- 哪个端口会流向后续的主干节点（KSampler、VAEEncode、SaveImage 等）？
- 哪个端口是节点"正经用法"的产物？
- 用户写"我用了 FaceDetailer 给脸修图"时心里想的是哪个输出？

对节点作者来说这个判断几乎没成本，因为写节点时就是最清楚它正经用法的人。

> 主产出判错的代价是用户在常见场景需要多写一行显式引用，不会导致错误，只是 DX 下降。可以后续根据使用反馈调整。

**识别触发条件的信号：**

1. 同一次运行中，节点产出多个同端口类型的输出
2. 这些输出的用途语义不对等（主干 vs 诊断 vs 特殊用途）
3. 只有其中一个会被下游主干节点消费

三条全中，套用此模式。

#### GUI 工具节点的省略

**触发场景：** ComfyUI 原生节点中，某些节点存在的唯一目的是为图形界面接线服务——减少视觉上的连线数量、提供拖拽便利、做接线中转。它们不承担任何数据变换职责，纯粹是 GUI 层的工具。

**典型案例：**

- **Pipe 系列**（`ToDetailerPipe` / `FromDetailerPipe` / `ToBasicPipe` / `FromBasicPipe` 等）—— 把多个独立数据（model、clip、vae、positive、negative、detector 等）打包成单一连接，让 GUI 中一根线代替十根线。
- **Reroute** —— 在 GUI 里中转连线走向，方便布线美观。
- **PrimitiveNode** —— 在 GUI 里把常量值显式化为节点，方便共享给多个消费者。

**DSL 层策略：不实现这些节点。**

代码 DSL 里没有"接线视觉混乱"的问题——端口池机制本身就在自动处理多端口传递。Pipe 节点在 DSL 层会变成纯负收益：多一个节点定义、多一个变量、多一种端口类型，换不来任何便利。

```kotlin
// 不要这样（模拟 Pipe 的写法）
val pipe = toDetailerPipe { 
    // model = ...; clip = ...; vae = ...; positive = ...; ... 
}
val detailer = faceDetailer { detailerPipe = pipe.detailerPipePort }

// 应该这样（直接用展开版本）
val detailer = faceDetailer {
    positive = positiveText.conditioningPort
    negative = negativeText.conditioningPort
    bboxDetector = bbox.bboxPort
    // model/clip/vae 由端口池自动取，无需显式写
}
```

**为什么省略：**

- DSL 不存在视觉接线问题，端口池已经在解决"多数据如何传递给下游"。Pipe 的存在价值在 GUI 层完全失效。
- 实现 Pipe 节点会引入额外的端口类型（DetailerPipePort 等），但这种端口类型本质是不透明数据块——它打包了什么、解包出什么，端口池层无法管理。是对端口池模型的概念污染。
- 用户写 DSL 时的心智成本是"我需要哪些数据"，Pipe 强行多出一层"我需要先打包再解包"，反向增加复杂度。

**前提条件：**

此模式成立的前提是被省略节点存在**展开版本**（直接接受独立输入参数）。Impact Pack 的 Pipe 系列均满足此条件——FaceDetailer、Detailer 系列都同时提供 Pipe 版本和展开版本。

**例外：仅有 Pipe 输入的节点。**

若某节点只接受 Pipe 输入而无展开版本，则必须实现对应的 Pipe 节点。届时按普通端口处理（DetailerPipePort 是 Port 的直接子类，平铺在端口类型列表中，不建 sealed Pipe 父类）。

实践中此类节点极少。Impact Pack 等主流插件的设计惯例是 Pipe 与展开版本并存。

**识别触发条件的信号：**

1. 节点的所有输入与输出在数据类型上完全对应（输入 X+Y+Z，输出 X+Y+Z 的打包/解包）
2. 节点不做任何数据变换，纯粹是格式重组
3. 节点存在的文档说明聚焦于"简化连线"、"方便接线"等 GUI 用语
4. 节点有"展开版本"的对应物可供直接使用

四条全中即为 GUI 工具节点，省略实现。

### 端口类型判定标准

**问题：** 一个新节点引入了某种数据产物（Model、Mask、UpscaleModel、某种 Detector……）。该不该把它提升为端口类型（纳入 PortManager 管理），还是作为节点间的直接引用处理？

**核心判据：扇入扇出。**

一个数据类型值得成为端口类型，当且仅当它在工作流中**多对多流动**：多种节点产出它，多种节点消费它，并且它会在主干上经过多手处理。

#### 现有端口类型的共性

| 类型           | 产出者示例                                   | 消费者示例                        |
|--------------|-----------------------------------------|------------------------------|
| Model        | Checkpoint, Lora, ModelSamplingDiscrete | Lora, KSampler               |
| Clip         | Checkpoint, Lora                        | CLIPTextEncode, Lora         |
| VAE          | Checkpoint, VAELoader                   | VAEDecode, VAEEncode         |
| Latent       | EmptyLatent, VAEEncode, KSampler        | KSampler, VAEDecode          |
| Image        | VAEDecode, LoadImage, 各类预处理             | SaveImage, 各类预处理, ControlNet |
| Conditioning | CLIPTextEncode, ControlNetApply         | KSampler, ControlNetApply    |
| BBox         | BBoxDetectorProvider                    | FaceDetailer                 |
| Segm         | SegmDetectorProvider                    | FaceDetailer                 |

每一种都是多产出者 × 多消费者，都会在池里**同时存在多个实例**，都需要自动取/歧义报错的规则来管理。

**注：** BBox 和 Segm 当前在项目中仅各有一对产出者/消费者实现，但在 ComfyUI 生态中为典型的多 × 多场景：

- **BBox 产出者：** UltralyticsDetectorProvider、MMDetDetectorProvider 等多种检测器提供节点
- **BBox 消费者：** FaceDetailer、BBOXDetailer、BBoxDetectorSEGS、ImpactSimpleDetectorSEGS 等
- **Segm 同理：** 多种检测器/分割器产出，多种 Detailer 和 SEGS 转换节点消费

判据看生态，不看项目当前实现进度。入池是符合"多 × 多"共性的决策，不是前瞻性投资。

#### 判定流程

**问三个问题：**

1. 有多少种节点产出它？
2. 有多少种节点消费它？
3. 同一个工作流里，池里是否会自然地出现该类型的多个实例？

**答案路径：**

- 多 × 多 × 是 → **入池**，建立端口类型
- 1 × 1 → **不入池**，走变量引用
- 多 × 1 或 1 × 多 → **倾向不入池**，但看具体场景（下一节）

#### 边界场景

**1 × 多（一种产出者，多种消费者）：** 池里最多只有一个实例，不会有歧义。不入池，节点暴露一个公开端口属性，需要的消费者直接引用。

**多 × 1（多种产出者，一种消费者）：** 看工作流里是否常出现"选一个产出者提供给消费者"的场景。如果消费者总是紧跟某个产出者使用，1:1
绑定处理。如果需要在多个产出者里挑一个，入池逼迫显式引用反而更清晰。

**UpscaleModel 的定位：** Loader 产出，Upscaler 消费。1 × 1。走变量引用（`loader.upscaleModelPort`），便利函数封装。不入池。

**BBox / Segm Detector 的定位：** 目前 Ultralytics 拆分后两个 Provider 各自产出，FaceDetailer 消费。当前是 1 × 1，可以不入池。但若未来引入其他
Detector 产出者或消费者（MMDet、SAM 相关节点），扇入扇出增加，届时重新评估。**暂时入池作为前瞻投资也可接受**——BBox/Segm 的语义独立性很强，不会被误当作其他类型。

**Mask 的定位：** 当前未实现。若开展 inpainting 工作流，SetLatentNoiseMask、MaskComposite、各种 inpainting 节点都会消费，预处理节点会产出——典型的多 ×
多。届时入池，成为第九个端口类型。

#### 抵抗诱惑：别为每个数据类型都建端口类型

每新增一种端口类型，都会增加：

- 一个 Port 子类
- 一个 Produces 接口
- PortManager 里的一组管理代码
- 所有消费该类型的节点需要声明 attach 规则

这些成本在 1 × 1 场景下换不到任何收益——变量引用一行代码搞定。只有在确实会出现歧义（池里多实例）、确实需要自动取的便利性时，入池才值得。

**结论简化为一句话：** 端口池管管线，不管配件。管线是多手流转的主干数据，配件是节点间的私有依赖。