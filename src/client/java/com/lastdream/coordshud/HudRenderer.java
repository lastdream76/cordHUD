package com.lastdream.coordshud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public final class HudRenderer {

    private static final int MODULE_HEIGHT = 14;
    private static final int HORIZONTAL_PADDING = 6;

    private HudRenderer() {
    }

    public static void render(DrawContext context, MinecraftClient client, boolean editorMode) {
        for (HudModule module : HudModule.values()) {
            if (!editorMode && !CoordsHudConfig.isModuleEnabled(module)) {
                continue;
            }

            CoordsHudConfig.ModuleSettings settings = CoordsHudConfig.getModuleSettings(module);
            String text = getModuleText(client, module);
            int width = client.textRenderer.getWidth(text) + HORIZONTAL_PADDING * 2;

            context.getMatrices().pushMatrix();
            context.getMatrices().translate(settings.x, settings.y);
            context.getMatrices().scale(settings.scale, settings.scale);
            context.fill(
                    0,
                    0,
                    width,
                    MODULE_HEIGHT,
                    CoordsHudConfig.getBackgroundColor(0x000000, settings.opacity)
            );
            int color = CoordsHudConfig.isModuleEnabled(module) ? getColor(module) : 0xFF888888;
            context.drawText(client.textRenderer, Text.literal(text), HORIZONTAL_PADDING, 3, color, false);
            context.getMatrices().popMatrix();
        }
    }

    public static HudModule getModuleAt(MinecraftClient client, double mouseX, double mouseY) {
        HudModule[] modules = HudModule.values();
        for (int i = modules.length - 1; i >= 0; i--) {
            HudModule module = modules[i];
            CoordsHudConfig.ModuleSettings settings = CoordsHudConfig.getModuleSettings(module);
            int width = client.textRenderer.getWidth(getModuleText(client, module)) + HORIZONTAL_PADDING * 2;
            if (mouseX >= settings.x && mouseX <= settings.x + width * settings.scale
                    && mouseY >= settings.y && mouseY <= settings.y + MODULE_HEIGHT * settings.scale) {
                return module;
            }
        }
        return null;
    }

    public static int getModuleWidth(MinecraftClient client, HudModule module) {
        return client.textRenderer.getWidth(getModuleText(client, module)) + HORIZONTAL_PADDING * 2;
    }

    private static String getModuleText(MinecraftClient client, HudModule module) {
        if (client.player == null || client.world == null) {
            return module.label;
        }

        int x = client.player.getBlockPos().getX();
        int y = client.player.getBlockPos().getY();
        int z = client.player.getBlockPos().getZ();

        return switch (module) {
            case COORDS -> "X: " + x + " Y: " + y + " Z: " + z;
            case FACING -> "Facing: " + getFacing(client.player.getHorizontalFacing());
            case BIOME -> "Biome: " + getBiomeName(client);
            case SPEED -> {
                double vx = client.player.getVelocity().x;
                double vz = client.player.getVelocity().z;
                yield String.format("Speed: %.2f m/s", Math.sqrt(vx * vx + vz * vz) * 20);
            }
            case ANGLE -> "Angle: " + (int) client.player.getYaw() + " / " + (int) client.player.getPitch();
            case TIME -> getTimeText(client);
            case DIMENSION -> "Dimension: " + getDimensionName(client.world.getRegistryKey());
            case FPS -> "FPS: " + client.getCurrentFps();
            case PING -> getPingText(client);
            case NETHER -> getNetherText(client, x, z);
        };
    }

    private static String getFacing(Direction direction) {
        return switch (direction) {
            case NORTH -> "N";
            case SOUTH -> "S";
            case EAST -> "E";
            case WEST -> "W";
            default -> "?";
        };
    }

    private static String getBiomeName(MinecraftClient client) {
        RegistryKey<Biome> biomeKey =
                client.world.getBiome(client.player.getBlockPos()).getKey().orElse(null);
        if (biomeKey == null) {
            return "Unknown";
        }
        String path = biomeKey.getValue().getPath().replace('_', ' ');
        if (path.isEmpty()) {
            return "Unknown";
        }
        return Character.toUpperCase(path.charAt(0)) + path.substring(1);
    }

    private static String getTimeText(MinecraftClient client) {
        long time = client.world.getTimeOfDay() % 24000;
        int hours = (int) ((time / 1000 + 6) % 24);
        int minutes = (int) ((time % 1000) * 60 / 1000);
        long day = client.world.getTimeOfDay() / 24000 + 1;
        return String.format("%02d:%02d (Day %d)", hours, minutes, day);
    }

    private static String getDimensionName(RegistryKey<World> key) {
        String path = key.getValue().getPath();
        if ("overworld".equals(path)) {
            return "Overworld";
        }
        if ("the_nether".equals(path)) {
            return "Nether";
        }
        if ("the_end".equals(path)) {
            return "The End";
        }
        String words = path.replace('_', ' ');
        if (words.isEmpty()) {
            return key.getValue().toString();
        }
        return Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }

    private static String getPingText(MinecraftClient client) {
        PlayerListEntry entry = client.getNetworkHandler() == null
                ? null
                : client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        return entry == null ? "Ping: N/A" : "Ping: " + entry.getLatency() + " ms";
    }

    private static String getNetherText(MinecraftClient client, int x, int z) {
        RegistryKey<World> dimension = client.world.getRegistryKey();
        if (World.OVERWORLD.equals(dimension)) {
            return "Nether: " + Math.floorDiv(x, 8) + ", " + Math.floorDiv(z, 8);
        }
        if (World.NETHER.equals(dimension)) {
            return "Overworld: " + (x * 8) + ", " + (z * 8);
        }
        return "Nether: N/A";
    }

    private static int getColor(HudModule module) {
        int color = switch (module) {
            case COORDS -> Formatting.WHITE.getColorValue();
            case FACING, PING -> Formatting.AQUA.getColorValue();
            case BIOME, DIMENSION -> Formatting.GREEN.getColorValue();
            case SPEED, FPS -> Formatting.YELLOW.getColorValue();
            case ANGLE -> Formatting.LIGHT_PURPLE.getColorValue();
            case TIME -> Formatting.GOLD.getColorValue();
            case NETHER -> Formatting.WHITE.getColorValue();
        };
        return 0xFF000000 | color;
    }
}
