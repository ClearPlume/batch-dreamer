# batch-dreamer

用 Kotlin 编写 ComfyUI 工作流，批量提交图像生成任务。

当一组图只需要更换提示词、模型或随机种子时，可以把变化的部分写成函数参数，把节点和连接保留在函数体里。需要对比两条采样路径时，可以让它们共享同一个模型，再分别引用各自的输出。循环、分支和函数调用都由 Kotlin 处理，ComfyUI 接收最终的节点图。

batch-dreamer 用 Kotlin DSL 表达这张图。节点输出带有类型，输入可以显式引用上游端口，也可以在来源唯一时自动连接。构图的结果是 ComfyUI API 使用的 JSON，构图本身不需要连接服务。

## 核心特性

- **类型化连接**。模型、CLIP、VAE、潜空间数据和图像等各有对应的端口类型，IDE 可以补全可用属性，编译器可以检查显式连接的类型。
- **自动接线**。节点按需从当前工作流查找输入。遇到多个同类型候选时，构图会停止并提示指定来源。
- **本地模型补全**。Gradle 扫描 ComfyUI 模型目录，按资源类别生成 Kotlin 枚举，调用侧可以直接选择本机的模型。
- **工作流复用**。已有 SDXL、MOSS 和 Anima 的工作流函数，覆盖采样、局部细化和超分等不同组合。批量任务通过本地 ComfyUI 队列执行。

## 使用示例

### 构建一张文生图工作流

下面的函数改编自 [WorkflowTest](src/test/kotlin/top/fallingangel/dreamer/WorkflowTest.kt)。调用方传入一个 Checkpoint、正负提示词、随机种子和输出目录，就能得到一份可以检查或提交的图。

```kotlin
import top.fallingangel.dreamer.config.*
import top.fallingangel.dreamer.line.int
import top.fallingangel.dreamer.node.core.*
import top.fallingangel.dreamer.workflow

fun textToImage(
    model: CheckpointModel,
    prompt: String,
    negativePrompt: String,
    imageSeed: ULong,
    outputDir: String,
) = workflow {
    checkpoint(model)
    val encoder = clipLastLayer(-2)

    val pos = textEncode {
        clip = encoder.clipPort
        text = prompt
    }
    val neg = textEncode {
        clip = encoder.clipPort
        text = negativePrompt
    }

    emptyLatent {
        width = int(1024)
        height = int(1536)
    }

    val sampled = ksampler {
        positive = pos.conditioningPort
        negative = neg.conditioningPort
        seed = imageSeed
        steps = 30
        cfg = 5.0
        sampler = Sampler.euler_ancestral
        scheduler = Scheduler.karras
        denoise = 1.0
    }

    vaeDecode(sampled.latentPort)
    imageSaver {
        name = "landscape"
        path = outputDir
        extension = Extension.png
    }
}
```

图中有两处值得留意。

- `checkpoint` 同时提供模型、CLIP 和 VAE。采样器可以自动找到唯一的模型，解码器也可以自动找到唯一的 VAE。
- `clipLastLayer` 又产生了一个 CLIP。此时原始 CLIP 和调整后的 CLIP 都可用，两个 `textEncode` 显式选择后者。正负条件也具有相同类型，由调用方分别赋给 `positive` 和 `negative`。

### 端口自动解析与显式引用

假设 `base` 和 `alternate` 是两个 Checkpoint，`style` 是一个 LoRA。`lora(style)` 默认只处理模型。要同时处理 CLIP，在 LoRA 内调用 `clip()`，也可以用 `clip(0.8)` 单独指定 CLIP 强度。只有一个 Checkpoint 时，两个输入都可以自动连接。

```kotlin
workflow {
    checkpoint(base)
    lora {
        lora = style
        clip()
    }
}
```

在 LoRA 节点前再加一行 `checkpoint(alternate)`，两个输入就各有两个候选。DSL 不会默认选择最后加载的模型。可以保留节点引用，明确指定 LoRA 应用在哪一组输出上。

```kotlin
workflow {
    val source = checkpoint(base)
    checkpoint(alternate)
    lora {
        model = source.modelPort
        lora = style
        clip {
            clip = source.clipPort
        }
    }
}
```

这两段只展示连接关系。要生成图片，还需要像前面的完整示例一样接入采样、解码和输出节点。

### 批量生成

把构图和提交分开，就能在提交前打印 JSON，也可以用普通 Kotlin 循环控制任务数量。下面沿用前面的 `textToImage`，为每条提示词分别提交两个固定种子的任务。

```kotlin
import top.fallingangel.dreamer.api.http
import top.fallingangel.dreamer.api.sendPrompt
import top.fallingangel.dreamer.config.CheckpointModel

suspend fun submitBatch(model: CheckpointModel, outputDir: String) {
    val prompts = listOf("a lake at dawn", "a lake at dusk")
    for (prompt in prompts) {
        for (seed in listOf(42uL, 43uL)) {
            val graph = textToImage(model, prompt, "blurry", seed, outputDir)
            http.sendPrompt(graph)
        }
    }
}
```

[ComfyApi.kt](src/main/kotlin/top/fallingangel/dreamer/api/ComfyApi.kt) 将图放入请求体的 `prompt` 字段，发送到本机的 `POST /prompt`。上例会提交四次请求，图片由 ComfyUI 在执行到保存节点时写出。只想检查图结构时，将 `http.sendPrompt(graph)` 换成 `println(graph)` 即可。

## 设计与实现

### 工作流与节点

每次调用 [`workflow { }`](src/main/kotlin/top/fallingangel/dreamer/Workflow.kt) 都会创建独立的节点列表和端口池。节点按代码中的调用顺序注册。

1. `Workflow` 扩展函数取得从 1 开始的节点 ID，创建节点并应用配置块。
2. `register` 调用节点的 `attach`，从已注册的上游输出中绑定输入。随后 `produce` 将当前节点声明的输出加入端口池。
3. DSL 块执行结束后，`build()` 逐个调用节点的 `toComfyApi()`。节点通过 `describe()` 提供参数、ComfyUI 节点类型和标题，最终按节点 ID 组装为 `JsonObject`。

例如，文生图示例中第一个节点加载 Checkpoint，第二个节点调整 CLIP 层数。第二个节点的输入在 JSON 中表示为：

```json
{
  "stop_at_clip_layer": -2,
  "clip": ["1", 1]
}
```

`"1"` 是上游节点 ID，数字 `1` 是从 0 开始的输出槽位。调用侧只需要认识 `clipPort`，槽位编号由节点实现维护。

### 类型化端口与解析规则

[`Port`](src/main/kotlin/top/fallingangel/dreamer/line/Port.kt) 保存产出节点和槽位。它的子类表示连接上传递的数据，例如 `ModelPort`、`ClipPort` 和 `ImagePort`。将 `source.clipPort` 赋给要求 `ModelPort` 的输入会在编译时失败。

节点通过 [`PortManager.bind`](src/main/kotlin/top/fallingangel/dreamer/line/PortManager.kt) 为指定属性启用自动解析。每次绑定只检查当前工作流中已经入池的同类型端口。

| 输入状态 | 处理方式 |
| --- | --- |
| 已显式赋值 | 保留调用方的选择 |
| 未赋值，只有一个候选 | 自动绑定 |
| 未赋值，没有候选 | 必填输入报错，可选输入保持未赋值 |
| 未赋值，有多个候选 | 报告类型和候选数量，要求显式指定 |

绑定不会消耗端口，后续节点仍可复用同一个输出。增加分支也可能让原先唯一的来源变得有歧义，此时需要补上显式引用。对于正负条件这样由用途区分的输入，`KSamplerNode` 直接要求调用方分别指定。

### 参数校验

类型相符只是连接成立的第一步。各节点在 `describe()` 中检查构图时已知的参数，例如：

- `KSamplerNode` 检查步数、CFG 和降噪强度，其中 `denoise` 取值为 0 到 1。
- `EmptyLatentNode` 的宽高可以是整数字面量，也可以来自上游的整数端口。对于 `int(1024)` 这样的字面量，节点能检查它是否为正数且能被 8 整除。上游计算结果要等到执行时才知道。

这划分了三类错误的发现时机。Kotlin 检查显式引用的类型，构图过程检查自动连接和已实现的参数约束，模型是否能加载、扩展是否可用等问题仍需在 ComfyUI 环境中验证。

### 模型资源代码生成

模型文件名会随本地安装情况变化。把文件名写成字符串容易拼错，手工维护一份模型清单又需要在增删文件时同步更新。

[构建脚本](build.gradle.kts) 中的 `comfyModelRegistry` 任务读取 `comfyModelsDir`，按目录扫描 `.safetensors`、`.ckpt`、`.pth` 和 `.pt` 文件。任务为每类资源生成一个 Kotlin 枚举，并将其写入 `build/generated/kotlin`。例如：

| 模型所在目录 | 生成的枚举 | 节点接受的接口 |
| --- | --- | --- |
| `checkpoints/` | `Checkpoint` | `CheckpointModel` |
| `diffusion_models/` | `UNet` | `UNetModel` |
| `loras/` | `LoRA` | `LoRAModel` |
| `ultralytics/bbox/` | `BBox` | `BBoxModel` |

枚举项取自不含扩展名的文件名，`value` 保存 ComfyUI 所需的相对路径。例如 `checkpoints/demo/landscape.safetensors` 对应 `Checkpoint.landscape`，提交时使用 `demo/landscape.safetensors`。

`compileKotlin` 依赖该任务。重新生成后，引用已删除模型的代码会在编译时暴露出来。节点只依赖[模型接口](src/main/kotlin/top/fallingangel/dreamer/config/ModelFiles.kt)，测试可以自行提供文件名。

### 工作流复用与组合

[workflow/prelude](src/main/kotlin/top/fallingangel/dreamer/workflow/prelude) 中的函数各自构图并提交，调用方可以按任务选择组合方式。

| 工作流 | 组合方式 |
| --- | --- |
| [SDXL 测试](src/main/kotlin/top/fallingangel/dreamer/workflow/prelude/SDXLTest.kt) | 从 Checkpoint 开始，传入提示词、尺寸和采样参数 |
| [SDXL 生产](src/main/kotlin/top/fallingangel/dreamer/workflow/prelude/SDXLProd.kt) | 分别细化面部和手部，再接入后续放大与采样步骤 |
| [MOSS](src/main/kotlin/top/fallingangel/dreamer/workflow/prelude/Moss.kt) | 通过可选的 `faceImprover` 配置局部细化流程 |
| [Anima](src/main/kotlin/top/fallingangel/dreamer/workflow/prelude/Anima.kt) | 接收模型加载和调度器构建函数，使用自定义采样流程，可通过 `upscaler = null` 跳过超分 |

例如 Anima 的 `schedulerLoader` 类型是 `Workflow.(Int) -> Unit`。调用方拿到步数后直接在当前图中创建调度器节点。这样，替换调度器时可以保留后续的采样、解码和保存逻辑。

## 设计取舍

### 哪些节点语义应该保留

节点实现需要生成 ComfyUI 能识别的类型、输入名和输出槽位。调用侧尽量保留熟悉的参数词汇，按 Kotlin 惯例使用驼峰命名，采样器等枚举值尽量沿用原始拼写。遇到由界面操作决定的结构，则重新考虑它在代码中的用途。

下面几个例子分别涉及输入决定输出、多个输出共享类型，以及只为方便连线而存在的节点。

### 由输入决定的互斥输出

`UltralyticsDetectorProvider` 通过模型路径区分边界框检测和分割。若一个 Kotlin 类始终公开两种输出，即使调用方选择了边界框模型，下游也能引用一个不适用的分割端口。

DSL 为两条路径分别定义了节点，序列化时仍然使用相同的 ComfyUI 节点类型。

| Kotlin 节点 | 输入资源 | 对外提供的端口 | 输出槽位 |
| --- | --- | --- | --- |
| `BBoxDetectorNode` | `BBoxModel` | `BBoxPort` | 0 |
| `SegmDetectorNode` | `SegmModel` | `SegmPort` | 1 |

这样会多维护一个类，但模型类别和可用输出在编写代码时就已确定。判断是否值得拆分时，关键在于输入选择是否改变了下游能够使用的端口。

### 同类型输出如何参与自动连接

`RegionDetailerNode` 对应 ComfyUI 的 `FaceDetailer`。它在一次执行中可以产生多种图像。如果四个图像端口全部加入端口池，后续节点即使只关心最终修复图，也要在多张中间图之间做选择。

| 输出 | 槽位 | 使用方式 |
| --- | --- | --- |
| `imagePort`，最终修复图 | 0 | 加入端口池 |
| `croppedRefinedPort`，裁切修复图 | 1 | 通过节点属性显式引用 |
| `croppedEnhancedAlphaPort`，带透明通道的裁切图 | 2 | 通过节点属性显式引用 |
| `maskPort`，遮罩 | 3 | 作为独立的 `MaskPort` 加入端口池 |
| `cnetImagesPort`，ControlNet 预处理图 | 5 | 通过节点属性显式引用 |

节点用 `output(...)` 标记参与自动连接的输出。选择依据是下游通常需要哪一份结果，槽位顺序只用于序列化。例如 `SamplerCustomNode` 将槽位 1 的 `denoisedLatentPort` 加入池，槽位 0 的 `latentPort` 供显式引用。

这个选择只减少该节点引入的歧义。若原图和修复图同时在池中，保存图片时仍需指定要保存哪一张。

### 图形界面的辅助节点

在画布上，Pipe 可以把模型、CLIP、VAE 和条件等多条连线打包，Reroute 可以改变连线走向，Primitive 可以让多个节点共享常量。在 Kotlin 中，局部变量能复用常量和端口，函数可以封装一组节点，连线也无需安排视觉走向。

因此，对于只承担上述职责的节点，DSL 直接使用 Kotlin 的表达能力。若某个下游接口确实要求特定的复合数据，仍需按接口要求构造它。

### 什么时候需要新的端口类型

设计节点时需要分别回答两个问题。

1. **这种数据是否需要独立的类型？** 如果两种输出不能互换，例如边界框检测器和分割检测器，独立类型能防止误接。
2. **这种输出是否适合自动连接？** 观察哪些节点会产生它、哪些节点会消费它，以及同一张图里有多个候选时，调用方如何选择。

模型、图像和潜空间数据会流经多种节点，来源唯一时自动连接可以省去反复传参。对于通常由一个加载器直接交给一个消费者的资源，局部引用往往更清楚。例如 `UpscalerNode` 提供类型化的 `UpscalerPort`，但不将它加入池。`imageScaleByModel(model)` 在函数内部创建加载器，并把端口直接交给放大节点。

## 项目结构

主要代码位于 [src/main/kotlin/top/fallingangel/dreamer](src/main/kotlin/top/fallingangel/dreamer)。

| 路径 | 职责 |
| --- | --- |
| `Generator.kt` | 配置批量任务，处理队列命令 |
| `Workflow.kt` | 注册节点并构建 API JSON |
| `line/` | 端口类型、输入值和连接解析 |
| `node/core/`、`node/impact/` | 节点实现及对应的 DSL 扩展函数 |
| `config/` | 模型接口、采样器、调度器等配置类型 |
| `workflow/prelude/` | 可直接调用的工作流函数 |
| `api/` | Ktor HTTP 客户端与 ComfyUI 请求 |

## 环境与运行

### 配置模型目录

使用 JDK 21 和仓库中的 Gradle Wrapper。在项目根目录的本地 `gradle.properties` 中设置模型根目录，例如：

```properties
comfyModelsDir=D:/ComfyUI/models
```

在项目根目录运行以下命令生成枚举。Windows PowerShell 下将 `./gradlew` 换成 `.\gradlew.bat`。

```sh
./gradlew comfyModelRegistry
```

检查生成的枚举，并将入口及工作流函数中引用的具体模型替换为本机可用的资源。**编译会检查所有主源码**，包括本次不调用的工作流和函数默认参数。若生成任务报告模型文件名包含非法字符，按报错列出的路径检查文件名。

### 提交任务与管理队列

1. 启动本地 ComfyUI，确保 API 可通过端口 `8188` 访问。按工作流安装所用节点，例如保存示例需要 `Image Saver Simple`，使用检测和细化流程时还需检查 Impact Pack、Impact Subpack 等扩展。
2. 打开 [Generator.kt](src/main/kotlin/top/fallingangel/dreamer/Generator.kt)，检查提示词、任务筛选条件、模型和重复次数。工作流函数中包含本机输出路径，运行前应改为自己的目录。
3. 在 IntelliJ IDEA 中运行 `Generator.kt` 的 `main`，在运行配置的程序参数中选择操作。

| 程序参数 | 行为 |
| --- | --- |
| 无参数 | 按入口代码批量提交任务。当前入口对每个选中的 Shot 调用 10 次 `anima`，每次生成新的随机种子 |
| `state` | 查询当前运行任务及队列状态 |
| `clear` | 清空待执行队列，随后中断当前任务，再次查询状态 |

**首次运行建议使用 `state`。** 无参数运行会直接提交任务。`clear` 作用于整个本地 ComfyUI 队列，也会影响其他客户端提交的任务。

## 测试

完成模型目录配置并确认主源码中的模型引用可解析后，运行：

```sh
./gradlew test
```

[节点测试](src/test/kotlin/top/fallingangel/dreamer/node) 检查单个节点的参数和输出结构。[工作流测试](src/test/kotlin/top/fallingangel/dreamer/WorkflowTest.kt) 覆盖缺少输入、同类型端口歧义、连接槽位以及完整工作流的 JSON 比对。

这些测试检查构图结果，无需启动 ComfyUI。实际出图还取决于本地模型、扩展和运行环境。

## 项目现状

batch-dreamer 是面向个人批量出图需求的 Kotlin 工具。当前使用方式是编辑 Kotlin 代码，选择已有工作流或用 DSL 组合节点，再由本地 ComfyUI 执行。仓库中的节点覆盖现有工作流用到的功能，接入其他节点时需要补充对应的 Kotlin 实现。

## 下一步：让一套生成方案能在不同工作流之间复用

假设已经为一组图选好了提示词、构图比例和随机种子，想换一个模型架构再跑一遍。哪些参数可以沿用，哪些地方需要重新写？

目前，调用方需要了解每条工作流的具体做法。仅以尺寸为例，MOSS 接收宽高比和总像素数，Anima 和 SDXL 接收宽度和高度。调度器的选择也各不相同，MOSS 接收枚举值，Anima 接收构建调度器的函数，SDXL 生产工作流则在函数内部指定调度器。切换工作流时，即使出图要求没有变，调用方也要重新组织参数。

下一步计划在现有节点 DSL 之上，把可复用的生成参数与具体的构图逻辑分开。初步设计涉及四个概念：

```text
预设 ── 本次 DSL 调整 ──→ 方案 ── 由所选架构解析 ──→ 计划
```

- **预设**只记录希望复用的参数，例如常用的采样步数和提示词前缀。预设与架构独立选择。
- **方案**汇集本次生成所需的参数。调用方可以沿用预设，只覆盖这次想改变的部分。
- **架构**负责解释方案，决定如何加载模型、计算尺寸、连接采样与局部细化节点。
- **计划**包含解析得到的具体工作流，供调用方打印检查或提交执行。

首先要验证的是，能否用同一段批量生成代码分别驱动 MOSS、Anima 和 SDXL。切换架构并选好相应的模型资源后，调用方应能沿用提示词、尺寸要求和种子，无需重写节点连接。对照三份计划生成的 JSON，就能检查这些要求在各自的工作流中如何生效，以及哪些差异仍需调用方明确选择。

有关参数覆盖规则、架构如何解释方案，以及仍待验证的问题，参见[生成预设与方案：概念设计](docs/generation-concepts.md)。
