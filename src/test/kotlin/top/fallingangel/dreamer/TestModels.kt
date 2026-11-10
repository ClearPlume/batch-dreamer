package top.fallingangel.dreamer

import top.fallingangel.dreamer.config.*

/*
 * 测试专用模型，不依赖本地模型目录生成的枚举
 */

data class TestCheckpoint(override val value: String = "test-checkpoint.safetensors") : CheckpointModel

data class TestUNet(override val value: String = "test-unet.safetensors") : UNetModel

data class TestClip(override val value: String = "test-clip.safetensors") : ClipModel

data class TestVae(override val value: String = "test-vae.safetensors") : VaeModel

data class TestLoRA(override val value: String = "test-lora.safetensors") : LoRAModel

data class TestUpscaler(override val value: String = "test-upscaler.pth") : UpscalerModel

data class TestBBox(override val value: String = "bbox/test-bbox.pt") : BBoxModel

data class TestSegm(override val value: String = "segm/test-segm.pt") : SegmModel

data class TestSam(override val value: String = "test-sam.pth") : SamModel
