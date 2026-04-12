package top.fallingangel.dreamer.config

@Suppress("unused")
enum class Sampling(val value: String) {
    EPS("eps"),
    VPred("v_prediction"),
    LCM("lcm"),
    X0("x0"),
    ImaToIma("img_to_img"),
}