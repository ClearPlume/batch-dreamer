# batch-dreamer

A Kotlin DSL tool for batch-building and submitting ComfyUI workflows.

## What It Does

Describe AI image generation tasks in structured Kotlin code, then batch-submit them to a local ComfyUI instance. Handles prompt assembly, node
wiring, seed randomization, and output path management.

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

## Architecture

```
Generator.kt              Entry point — define shots, configure workflow, submit
  generate(mode) { }      Batch control (repeat count, test vs production)
    workflow { }          DSL — wire nodes, configure parameters
      ComfyNode           Abstract base for all nodes
      PortManager         Tracks produced ports, resolves node connections
      http.sendPrompt()   Submits built JSON to ComfyUI (localhost:8188)
```

The codebase is currently mid-refactor. The new type-safe node system (`node/`) is being built to replace the previous template-based
`WorkflowBuilder`.

## Node Packages

Nodes live under `node/`, organized by the ComfyUI extension they belong to:

| Package       | Source                                                                 |
|---------------|------------------------------------------------------------------------|
| `node/core`   | ComfyUI built-in nodes                                                 |
| `node/impact` | comfyui-impact-pack + comfyui-impact-subpack (merged into one package) |
| `node/<ext>`  | Other extensions, one package each                                     |

## Key Concepts

### `Shot` — Prompt Structure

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
- JDK 21

## Running

```bash
./gradlew run                    # Submit configured shots
./gradlew run --args="state"     # Check queue state
./gradlew run --args="clear"     # Clear queue and interrupt current job
```