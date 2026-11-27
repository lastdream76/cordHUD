package com.lastdream.coordshud;

public enum HudModule {
    COORDS("Coordinates"),
    FACING("Facing"),
    BIOME("Biome"),
    SPEED("Speed"),
    ANGLE("Angle"),
    TIME("Time"),
    DIMENSION("Dimension"),
    FPS("FPS"),
    PING("Ping"),
    NETHER("Nether coordinates");

    public final String label;

    HudModule(String label) {
        this.label = label;
    }

    public int defaultX() {
        return CoordsHudConfig.DEFAULT_HUD_X;
    }

    public int defaultY() {
        return CoordsHudConfig.DEFAULT_HUD_Y + ordinal() * 18;
    }
}
