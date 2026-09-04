package com.lastdream.coordshud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class CoordsHudConfig {

    public static final int DEFAULT_HUD_X = 10;
    public static final int DEFAULT_HUD_Y = 20;
    public static final float DEFAULT_GUI_SCALE = 1.0f;
    public static final int HUD_WIDTH = 160;
    public static final int HUD_HEIGHT = 90;
    public static final int DEFAULT_BACKGROUND_OPACITY = 170;
    public static final float MIN_GUI_SCALE = 0.5f;
    public static final float MAX_GUI_SCALE = 3.0f;
    public static final float GUI_SCALE_STEP = 0.1f;

    public static boolean showCoords = true;
    public static boolean showFacing = true;
    public static boolean showBiome = true;
    public static boolean showSpeed = true;
    public static boolean showAngle = true;
    public static boolean showTime = true;
    public static boolean enableZoom = true;

    public static int hudX = DEFAULT_HUD_X;
    public static int hudY = DEFAULT_HUD_Y;
    public static float guiScale = DEFAULT_GUI_SCALE;
    public static int backgroundOpacity = DEFAULT_BACKGROUND_OPACITY;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static int getScaledHudWidth() {
        return Math.round(HUD_WIDTH * guiScale);
    }

    public static int getScaledHudHeight() {
        return Math.round(HUD_HEIGHT * guiScale);
    }

    public static void increaseScale() {
        setGuiScale(guiScale + GUI_SCALE_STEP);
    }

    public static void decreaseScale() {
        setGuiScale(guiScale - GUI_SCALE_STEP);
    }

    public static void setGuiScale(float scale) {
        guiScale = Math.round(Math.max(MIN_GUI_SCALE, Math.min(MAX_GUI_SCALE, scale)) * 10.0f) / 10.0f;
    }

    public static void resetLayout() {
        hudX = DEFAULT_HUD_X;
        hudY = DEFAULT_HUD_Y;
        guiScale = DEFAULT_GUI_SCALE;
    }

    public static void setBackgroundOpacity(int opacity) {
        backgroundOpacity = Math.max(0, Math.min(255, opacity));
    }

    public static int getBackgroundColor(int rgb) {
        return (backgroundOpacity << 24) | (rgb & 0x00FFFFFF);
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
                data.hudX = hudX;
                data.hudY = hudY;
                data.showCoords = showCoords;
                data.showFacing = showFacing;
                data.showBiome = showBiome;
                data.showSpeed = showSpeed;
                data.showAngle = showAngle;
                data.showTime = showTime;
                data.guiScale = guiScale;
                data.backgroundOpacity = backgroundOpacity;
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
                hudX = data.hudX;
                hudY = data.hudY;
                showCoords = data.showCoords;
                showFacing = data.showFacing;
                showBiome = data.showBiome;
                showSpeed = data.showSpeed;
                showAngle = data.showAngle;
                showTime = data.showTime;
                setGuiScale(data.guiScale);
                setBackgroundOpacity(data.backgroundOpacity);
                enableZoom = data.enableZoom;
            }
        } catch (Exception e) {
            System.err.println("Failed to load CoordsHUD config, using defaults.");
            e.printStackTrace();
        }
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
    }
}
