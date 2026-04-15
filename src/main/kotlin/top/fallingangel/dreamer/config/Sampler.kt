package top.fallingangel.dreamer.config

enum class Sampler(val value: String) {
    Euler("euler"),
    EulerAncestral("euler_ancestral"),
    ResCfgPP("res_multistep_cfg_pp"),
}