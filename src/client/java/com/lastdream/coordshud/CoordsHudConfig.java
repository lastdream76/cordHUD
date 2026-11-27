package com.lastdream.coordshud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class CoordsHudConfig {

    public static final int DEFAULT_HUD_X = 10;
    public static final int DEFAULT_HUD_Y = 20;
    public static final float DEFAULT_GUI_SCALE = 1.0f;
    public static final int DEFAULT_BACKGROUND_OPACITY = 170;
    public static final float MIN_GUI_SCALE = 0.5f;
    public static final float MAX_GUI_SCALE = 3.0f;

    public static boolean enableZoom = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final EnumMap<HudModule, ModuleSettings> MODULE_SETTINGS = new EnumMap<>(HudModule.class);

    static {
        resetLayout();
    }

    public static ModuleSettings getModuleSettings(HudModule module) {
        return MODULE_SETTINGS.computeIfAbsent(module, CoordsHudConfig::createDefaultSettings);
    }

    public static boolean isModuleEnabled(HudModule module) {
        return getModuleSettings(module).enabled;
    }

    public static void setModuleEnabled(HudModule module, boolean enabled) {
        getModuleSettings(module).enabled = enabled;
    }

    public static void setModuleScale(HudModule module, float scale) {
        getModuleSettings(module).scale = clampScale(scale);
    }

    public static void setModulePosition(HudModule module, int x, int y) {
        ModuleSettings settings = getModuleSettings(module);
        settings.x = Math.max(0, x);
        settings.y = Math.max(0, y);
    }

    public static void resetLayout() {
        for (HudModule module : HudModule.values()) {
            ModuleSettings settings = getModuleSettings(module);
            settings.x = module.defaultX();
            settings.y = module.defaultY();
            settings.scale = DEFAULT_GUI_SCALE;
        }
    }

    public static void setModuleOpacity(HudModule module, int opacity) {
        getModuleSettings(module).opacity = clampOpacity(opacity);
    }

    public static int getBackgroundColor(int rgb, int opacity) {
        return (clampOpacity(opacity) << 24) | (rgb & 0x00FFFFFF);
    }

    private static Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("coordshud.json");
    }

    public static void save() {
        try {
            Path path = getConfigPath();
            Files.createDirectories(path.getParent());

            try (Writer writer = Files.newBufferedWriter(path)) {
                ConfigData data = new ConfigData();
                data.modules = new HashMap<>();
                for (HudModule module : HudModule.values()) {
                    data.modules.put(module.name(), getModuleSettings(module));
                }
                data.enableZoom = enableZoom;

                GSON.toJson(data, writer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void load() {
        Path path = getConfigPath();
        
        if (!Files.exists(path)) {
            save(); // Create default config if it doesn't exist
            return;
        }

        try (Reader reader = Files.newBufferedReader(path)) {
            ConfigData data = GSON.fromJson(reader, ConfigData.class);
            if (data != null) {
                enableZoom = data.enableZoom;

                if (data.modules == null || data.modules.isEmpty()) {
                    loadLegacySettings(data);
                } else {
                    resetLayout();
                    for (HudModule module : HudModule.values()) {
                        ModuleSettings saved = data.modules.get(module.name());
                        if (saved != null) {
                            ModuleSettings settings = getModuleSettings(module);
                            settings.enabled = saved.enabled;
                            settings.x = Math.max(0, saved.x);
                            settings.y = Math.max(0, saved.y);
                            settings.scale = clampScale(saved.scale);
                            settings.opacity = clampOpacity(
                                    saved.opacity < 0 ? data.backgroundOpacity : saved.opacity
                            );
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load CoordsHUD config, using defaults.");
            e.printStackTrace();
        }
    }

    private static void loadLegacySettings(ConfigData data) {
        float legacyScale = clampScale(data.guiScale);
        int legacyX = Math.max(0, data.hudX);
        int legacyY = Math.max(0, data.hudY);
        for (HudModule module : HudModule.values()) {
            ModuleSettings settings = getModuleSettings(module);
            settings.x = legacyX;
            settings.y = legacyY + module.ordinal() * 18;
            settings.scale = legacyScale;
            settings.opacity = clampOpacity(data.backgroundOpacity);
        }
        getModuleSettings(HudModule.COORDS).enabled = data.showCoords;
        getModuleSettings(HudModule.FACING).enabled = data.showFacing;
        getModuleSettings(HudModule.BIOME).enabled = data.showBiome;
        getModuleSettings(HudModule.SPEED).enabled = data.showSpeed;
        getModuleSettings(HudModule.ANGLE).enabled = data.showAngle;
        getModuleSettings(HudModule.TIME).enabled = data.showTime;
    }

    private static ModuleSettings createDefaultSettings(HudModule module) {
        ModuleSettings settings = new ModuleSettings();
        settings.x = module.defaultX();
        settings.y = module.defaultY();
        settings.scale = DEFAULT_GUI_SCALE;
        settings.opacity = DEFAULT_BACKGROUND_OPACITY;
        return settings;
    }

    private static float clampScale(float scale) {
        if (!Float.isFinite(scale)) {
            return DEFAULT_GUI_SCALE;
        }
        return Math.round(Math.max(MIN_GUI_SCALE, Math.min(MAX_GUI_SCALE, scale)) * 10.0f) / 10.0f;
    }

    private static int clampOpacity(int opacity) {
        return Math.max(0, Math.min(255, opacity));
    }

    public static final class ModuleSettings {
        public int x = DEFAULT_HUD_X;
        public int y = DEFAULT_HUD_Y;
        public float scale = DEFAULT_GUI_SCALE;
        public boolean enabled = true;
        public int opacity = -1;
    }

    private static class ConfigData {
        int hudX = DEFAULT_HUD_X;
        int hudY = DEFAULT_HUD_Y;
        boolean showCoords = true;
        boolean showFacing = true;
        boolean showBiome = true;
        boolean showSpeed = true;
        boolean showAngle = true;
        boolean showTime = true;
        float guiScale = DEFAULT_GUI_SCALE;
        int backgroundOpacity = DEFAULT_BACKGROUND_OPACITY;
        boolean enableZoom = true;
        Map<String, ModuleSettings> modules;
    }
}
