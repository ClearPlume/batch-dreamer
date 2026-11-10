package top.fallingangel.dreamer.config

@Suppress("unused")
enum class AspectRatio(val value: String) {
    /**
     * 1:1
     */
    Square("1:1 (Square)"),

    /**
     * 2:3
     */
    PortraitPhoto("2:3 (Portrait Photo)"),

    /**
     * 3:2
     */
    Photo("3:2 (Photo)"),

    /**
     * 3:4
     */
    PortraitStandard("3:4 (Portrait Standard)"),

    /**
     * 4:3
     */
    Standard("4:3 (Standard)"),

    /**
     * 9:16
     */
    PortraitWidescreen("9:16 (Portrait Widescreen)"),

    /**
     * 16:9
     */
    Widescreen("16:9 (Widescreen)"),

    /**
     * 21:9
     */
    Ultrawide("21:9 (Ultrawide)"),
}
